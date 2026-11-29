package com.proyecto.taller1.service;

import com.proyecto.taller1.model.*;
import com.proyecto.taller1.repository.*;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Objects;

@Service
public class TextoService {
    private final TextoRepo repo;
    private final AreaRepo areaRepo;
    private final EditorialRepo editorialRepo;
    private final TipoRepo tipoRepo;
    private final AutorRepo autorRepo;
    private final JdbcTemplate jdbc;

    // Carpeta del proyecto, sin modificar application.properties.
    // Debe ser accesible para el proceso Java y tener espacio suficiente.
    private final Path carpetaDocumentos = Path.of("uploads", "textos").toAbsolutePath().normalize();

    public TextoService(TextoRepo repo, AreaRepo areaRepo,
                        EditorialRepo editorialRepo, TipoRepo tipoRepo,
                        AutorRepo autorRepo, JdbcTemplate jdbc) {
        this.repo = repo;
        this.areaRepo = areaRepo;
        this.editorialRepo = editorialRepo;
        this.tipoRepo = tipoRepo;
        this.autorRepo = autorRepo;
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public List<TextoE> listarTodos() {
        List<TextoE> lista = repo.findAllByOrderByCodtDesc();
        lista.forEach(this::cargarRelaciones);
        lista.sort(Comparator.comparing(TextoE::getCodt).reversed());
        return lista;
    }

    @Transactional(readOnly = true)
    public List<TextoE> listarActivos() {
        return listarTodos().stream()
            .filter(t -> Integer.valueOf(1).equals(t.getEstado())).toList();
    }

    @Transactional(readOnly = true)
    public List<TextoE> listarBajas() {
        return listarTodos().stream()
            .filter(t -> Integer.valueOf(0).equals(t.getEstado())).toList();
    }

    // B-20: textos activos cuyo tipo es digital (TIPOS.SW = 1) y que ya tienen
    // un PDF cargado en TIPOTEX.DOCUM. Se usa como fuente del catalogo publico.
    @Transactional(readOnly = true)
    public List<TextoE> listarDigitales() {
        return listarTodos().stream()
            .filter(t -> Integer.valueOf(1).equals(t.getEstado()))
            .filter(t -> t.getArea() != null && Integer.valueOf(1).equals(t.getArea().getEstado()))
            .filter(t -> t.getEditorial() != null && Integer.valueOf(1).equals(t.getEditorial().getEstado()))
            .filter(t -> t.getTipo() != null
                    && Integer.valueOf(1).equals(t.getTipo().getEstado())
                    && Integer.valueOf(1).equals(t.getTipo().getSw()))
            .filter(t -> t.getDocum() != null && !t.getDocum().isBlank())
            .toList();
    }

    @Transactional(readOnly = true)
    public Optional<TextoE> obtenerPorId(Integer codt) {
        return repo.findById(codt).map(t -> {
            cargarRelaciones(t);
            return t;
        });
    }

    // Filtros B-10, por titulo o autor, editorial, area, tipo y estado.
    // Paginacion de 15 elementos. Repo se mantiene minimalista como el de Autores.
    @Transactional(readOnly = true)
    public Page<TextoE> buscar(String busqueda, Integer area, Integer editorial,
                               Integer tipo, Integer estado, int pagina) {
        if (pagina < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pagina invalida");
        }
        if (estado != null && estado != -1 && estado != 0 && estado != 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado invalido");
        }
        String buscado = normalizar(busqueda);
        List<TextoE> lista = new ArrayList<>();
        for (TextoE texto : repo.findAllByOrderByCodtDesc()) {
            cargarRelaciones(texto);
            if (area != null && area != 0 && !area.equals(texto.getArea().getCoda())) continue;
            if (editorial != null && editorial != 0 && !editorial.equals(texto.getEditorial().getCode())) continue;
            if (tipo != null && tipo != 0 && !tipo.equals(texto.getCodtipo())) continue;
            if (estado != null && estado != -1 && !estado.equals(texto.getEstado())) continue;

            boolean coincide = buscado.isEmpty() || normalizar(texto.getTitulo()).contains(buscado);
            if (!coincide) {
                for (Integer codigoAutor : texto.getAutoresCodigos()) {
                    Optional<AutorE> encontrado = autorRepo.findById(codigoAutor);
                    if (encontrado.isEmpty()) continue;
                    AutorE autor = encontrado.get();
                    String nombre = valor(autor.getNombre()) + " " + valor(autor.getAp()) + " " + valor(autor.getAm());
                    if (normalizar(nombre).contains(buscado)) {
                        coincide = true;
                        break;
                    }
                }
            }
            if (coincide) lista.add(texto);
        }
        lista.sort(Comparator.comparing(TextoE::getCodt).reversed());
        int inicio = (int) Math.min((long) pagina * 15L, lista.size());
        int fin = Math.min(inicio + 15, lista.size());
        return new PageImpl<>(lista.subList(inicio, fin), PageRequest.of(pagina, 15), lista.size());
    }

    @Transactional
    public TextoE guardar(TextoE datos) {
        validarTexto(datos);
        Integer codtipo = codigoTipoSolicitado(datos);
        if (codtipo == null || codtipo == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seleccione un tipo de texto");
        }
        validarTipo(codtipo);
        // Bloqueo transaccional para evitar codigos duplicados al generar CODT manualmente.
        jdbc.execute("SELECT pg_advisory_xact_lock(482010)");
        Integer nuevoCodt = jdbc.queryForObject(
            "SELECT COALESCE(MAX(codt),0)+1 FROM textos", Integer.class);
        datos.setCodt(nuevoCodt);
        datos.setEstado(1);
        asignarAreaYEditorial(datos);
        repo.saveAndFlush(datos);
        guardarTipoInterno(nuevoCodt, codtipo);
        if (datos.getAutoresCodigos() != null) {
            guardarAutoresInterno(nuevoCodt, datos.getAutoresCodigos());
        }
        cargarRelaciones(datos);
        return datos;
    }

    @Transactional
    public Optional<TextoE> actualizar(Integer codt, TextoE datos) {
        validarTexto(datos);
        return repo.findById(codt).map(actual -> {
            actual.setTitulo(datos.getTitulo().trim());
            actual.setResumen(datos.getResumen());
            actual.setIsbn(datos.getIsbn());
            actual.setEdicion(datos.getEdicion());
            actual.setFechapub(datos.getFechapub());
            actual.setArea(datos.getArea());
            actual.setEditorial(datos.getEditorial());
            asignarAreaYEditorial(actual);
            repo.saveAndFlush(actual);

            Integer codtipo = codigoTipoSolicitado(datos);
            if (codtipo != null && codtipo != 0) guardarTipoInterno(codt, codtipo);
            // Si no se envia autoresCodigos se conserva la relacion previa.
            // Si se envia [] se eliminan los autores asignados.
            if (datos.getAutoresCodigos() != null) {
                guardarAutoresInterno(codt, datos.getAutoresCodigos());
            }
            cargarRelaciones(actual);
            return actual;
        });
    }

    @Transactional
    public TextoE asignarTipo(Integer codt, Integer codtipo) {
        TextoE texto = buscarExistente(codt);
        guardarTipoInterno(codt, codtipo);
        cargarRelaciones(texto);
        return texto;
    }

    @Transactional
    public boolean eliminar(Integer codt) {
        return cambiarEstado(codt, 0);
    }

    @Transactional
    public boolean habilitar(Integer codt) {
        return cambiarEstado(codt, 1);
    }

    private boolean cambiarEstado(Integer codt, int estado) {
        Optional<TextoE> encontrado = repo.findById(codt);
        if (encontrado.isEmpty()) return false;
        encontrado.get().setEstado(estado);
        repo.save(encontrado.get());
        return true;
    }

    private TextoE buscarExistente(Integer codt) {
        return repo.findById(codt).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el texto"));
    }

    private void validarTexto(TextoE datos) {
        if (datos == null || datos.getTitulo() == null ||
            datos.getTitulo().isBlank() || datos.getTitulo().length() > 150) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Titulo obligatorio (maximo 150)");
        }
        if (datos.getResumen() != null && datos.getResumen().length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Resumen maximo 1000 caracteres");
        }
        if (datos.getIsbn() != null && datos.getIsbn().length() > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ISBN maximo 20 caracteres");
        }
        if (datos.getEdicion() != null && datos.getEdicion() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Edicion invalida");
        }
        if (datos.getArea() == null || datos.getArea().getCoda() == null ||
            datos.getEditorial() == null || datos.getEditorial().getCode() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Area y editorial obligatorias");
        }
    }

    private void asignarAreaYEditorial(TextoE datos) {
        AreaE area = areaRepo.findById(datos.getArea().getCoda()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.BAD_REQUEST, "El area no existe"));
        EditorialE editorial = editorialRepo.findById(datos.getEditorial().getCode()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.BAD_REQUEST, "La editorial no existe"));
        if (!Integer.valueOf(1).equals(area.getEstado()) ||
            !Integer.valueOf(1).equals(editorial.getEstado())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Area o editorial dada de baja");
        }
        datos.setArea(area);
        datos.setEditorial(editorial);
    }

    private Integer codigoTipoSolicitado(TextoE datos) {
        if (datos.getCodtipo() != null) return datos.getCodtipo();
        return datos.getTipo() == null ? null : datos.getTipo().getCodtipo();
    }

    private TipoE validarTipo(Integer codtipo) {
        if (codtipo == null || codtipo <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seleccione un tipo valido");
        }
        TipoE tipo = tipoRepo.findById(codtipo).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tipo no existe"));
        if (!Integer.valueOf(1).equals(tipo.getEstado())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo dado de baja");
        }
        return tipo;
    }

    // TIPOTEX: conserva el documento solo si sigue seleccionado el MISMO tipo digital.
    // Sin stream().findFirst(), pues DOCUM puede ser NULL para textos impresos.
    private void guardarTipoInterno(Integer codt, Integer codtipo) {
        TipoE tipo = validarTipo(codtipo);
        // Una fila puede tener DOCUM NULL: no usar stream().findFirst().
        List<Object[]> anteriores = jdbc.query(
            "SELECT codtipo, docum FROM tipotex WHERE codt = ? ORDER BY codtipo",
            (rs, n) -> new Object[]{rs.getInt("codtipo"), rs.getString("docum")}, codt);
        String documento = null;
        for (Object[] anterior : anteriores) {
            int codigoAnterior = (Integer) anterior[0];
            String nombreAnterior = (String) anterior[1];
            if (codigoAnterior == codtipo && Integer.valueOf(1).equals(tipo.getSw())) {
                documento = nombreAnterior;
            } else if (nombreAnterior != null) {
                borrarDespuesDeConfirmar(nombreAnterior);
            }
        }
        jdbc.update("DELETE FROM tipotex WHERE codt = ?", codt);
        jdbc.update("INSERT INTO tipotex (codt, codtipo, docum) VALUES (?, ?, ?)",
            codt, codtipo, documento);
    }

    private void guardarAutoresInterno(Integer codt, List<Integer> autores) {
        Set<Integer> codigos = new LinkedHashSet<>(autores);
        for (Integer codigo : codigos) {
            if (codigo == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Autor invalido");
            }
            AutorE autor = autorRepo.findById(codigo).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existe el autor " + codigo));
            if (!Integer.valueOf(1).equals(autor.getEstado())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Autor dado de baja " + codigo);
            }
        }
        jdbc.update("DELETE FROM escriben WHERE codt = ?", codt);
        for (Integer codigo : codigos) {
            jdbc.update("INSERT INTO escriben (coda, codt) VALUES (?, ?)", codigo, codt);
        }
    }

    private void cargarRelaciones(TextoE texto) {
        texto.setTipo(null);
        texto.setCodtipo(null);
        texto.setDocum(null);
        List<Object[]> tipos = jdbc.query(
            "SELECT codtipo, docum FROM tipotex WHERE codt = ? ORDER BY codtipo",
            (rs, n) -> new Object[] { rs.getInt("codtipo"), rs.getString("docum") },
            texto.getCodt());
        if (!tipos.isEmpty()) {
            Integer codtipo = (Integer) tipos.get(0)[0];
            texto.setCodtipo(codtipo);
            texto.setTipo(tipoRepo.findById(codtipo).orElse(null));
            texto.setDocum((String) tipos.get(0)[1]);
        }
        texto.setAutoresCodigos(jdbc.queryForList(
            "SELECT coda FROM escriben WHERE codt = ? ORDER BY coda", Integer.class, texto.getCodt()));
    }

    // PDF fisico: uploads/textos. Solo se guarda su NOMBRE en TIPOTEX.docum.
    // El limite de 1MB respeta la configuracion sin cambios de application.properties.
    @Transactional
    public TextoE subirDocumento(Integer codt, MultipartFile archivo) {
        TextoE texto = buscarExistente(codt);
        Integer sw = jdbc.query(
            "SELECT t.sw FROM tipotex tt JOIN tipos t ON t.codtipo=tt.codtipo WHERE tt.codt=?",
            rs -> rs.next() ? rs.getInt(1) : null, codt);
        if (!Integer.valueOf(1).equals(sw)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Debe seleccionar un tipo digital (SW=1)");
        }
        String previo = jdbc.query(
            "SELECT docum FROM tipotex WHERE codt=?",
            rs -> rs.next() ? rs.getString(1) : null, codt);
        String nuevo = almacenarPdf(archivo);
        jdbc.update("UPDATE tipotex SET docum=? WHERE codt=?", nuevo, codt);
        if (previo != null && !previo.equals(nuevo)) borrarDespuesDeConfirmar(previo);
        cargarRelaciones(texto);
        return texto;
    }

    // Guardado integrado: registro, autores, tipo y PDF en la misma operacion HTTP.
    // La transaccion protege los datos de PostgreSQL y elimina archivos nuevos en rollback.
    @Transactional
    public TextoE guardarCompleto(TextoE datos, MultipartFile archivo) {
        Integer codigoTipo = codigoTipoSolicitado(datos);
        TipoE tipo = validarTipo(codigoTipo);
        if (Integer.valueOf(1).equals(tipo.getSw())) validarPdf(archivo);
        else if (archivo != null && !archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tipo impreso no admite PDF");
        }
        TextoE texto = guardar(datos);
        if (Integer.valueOf(1).equals(tipo.getSw())) return subirDocumento(texto.getCodt(), archivo);
        return texto;
    }

    @Transactional
    public TextoE actualizarCompleto(Integer codt, TextoE datos, MultipartFile archivo) {
        TextoE anterior = buscarExistente(codt);
        cargarRelaciones(anterior);
        Integer codigoTipo = codigoTipoSolicitado(datos);
        if (codigoTipo == null || codigoTipo == 0) codigoTipo = anterior.getCodtipo();
        TipoE tipo = validarTipo(codigoTipo);
        if (archivo != null && !archivo.isEmpty()) {
            if (!Integer.valueOf(1).equals(tipo.getSw())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tipo impreso no admite PDF");
            }
            validarPdf(archivo);
        } else if (Integer.valueOf(1).equals(tipo.getSw()) &&
                   (anterior.getDocum() == null || !Objects.equals(codigoTipo, anterior.getCodtipo()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe adjuntar un PDF digital");
        }
        if (codigoTipoSolicitado(datos) == null) datos.setCodtipo(codigoTipo);
        TextoE actualizado = actualizar(codt, datos).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Texto inexistente"));
        if (archivo != null && !archivo.isEmpty()) subirDocumento(codt, archivo);
        return actualizado;
    }

    private void validarPdf(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seleccione un documento PDF");
        }
        if (archivo.getSize() > 1024L * 1024L) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "El archivo supera el limite de 1 MB (configuracion actual)");
        }
    }

    private String almacenarPdf(MultipartFile archivo) {
        validarPdf(archivo);
        String nombre = UUID.randomUUID() + ".pdf";
        Path destino = carpetaDocumentos.resolve(nombre).normalize();
        try {
            byte[] contenido = archivo.getBytes();
            if (contenido.length < 5 ||
                !"%PDF-".equals(new String(contenido, 0, 5, StandardCharsets.US_ASCII))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El documento no es un PDF valido");
            }
            Files.createDirectories(carpetaDocumentos);
            Files.write(destino, contenido);
            // Si falla el INSERT/UPDATE o el COMMIT, no dejar el archivo nuevo huerfano.
            if (TransactionSynchronizationManager.isSynchronizationActive()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override public void afterCompletion(int status) {
                        if (status != STATUS_COMMITTED) borrarFisicamente(nombre);
                    }
                });
            }
            return nombre;
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IOException e) {
            borrarFisicamente(nombre);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "No se pudo almacenar el PDF", e);
        }
    }

    private void borrarFisicamente(String nombre) {
        if (nombre == null || !nombre.matches("[0-9a-fA-F-]{36}\\.pdf")) return;
        Path archivo = carpetaDocumentos.resolve(nombre).normalize();
        if (!archivo.startsWith(carpetaDocumentos)) return;
        try { Files.deleteIfExists(archivo); } catch (IOException ignored) { }
    }

    private void borrarDespuesDeConfirmar(String nombre) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) return;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { borrarFisicamente(nombre); }
        });
    }

    @Transactional(readOnly = true)
    public Resource descargarDocumento(Integer codt) {
        buscarExistente(codt);
        List<String> nombres = jdbc.query(
            "SELECT docum FROM tipotex WHERE codt = ? AND docum IS NOT NULL",
            (rs, n) -> rs.getString("docum"), codt);
        if (nombres.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Este texto no tiene PDF");
        }
        String nombre = nombres.get(0);
        // Impide rutas absolutas y caracteres de traversal. Soporta PDFs nuevos
        // generados por este codigo, y no descarga nombres arbitrarios de BD.
        if (!nombre.matches("[0-9a-fA-F-]{36}\\.pdf")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nombre de PDF no reconocido");
        }
        Path ruta = carpetaDocumentos.resolve(nombre).normalize();
        if (!ruta.startsWith(carpetaDocumentos) || !Files.isRegularFile(ruta)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontro el PDF fisico");
        }
        try {
            return new UrlResource(ruta.toUri());
        } catch (MalformedURLException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "No se pudo leer el documento", ex);
        }
    }

    private String valor(String texto) {
        return texto == null ? "" : texto;
    }

    private String normalizar(String texto) {
        return Normalizer.normalize(valor(texto), Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "")
            .trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
