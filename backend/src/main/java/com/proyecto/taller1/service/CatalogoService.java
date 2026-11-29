package com.proyecto.taller1.service;

import com.proyecto.taller1.model.AreaE;
import com.proyecto.taller1.model.AutorE;
import com.proyecto.taller1.model.EditorialE;
import com.proyecto.taller1.model.TextoE;
import com.proyecto.taller1.model.TipoE;
import com.proyecto.taller1.repository.AreaRepo;
import com.proyecto.taller1.repository.AutorRepo;
import com.proyecto.taller1.repository.EditorialRepo;
import com.proyecto.taller1.repository.TipoRepo;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * B-20. Catalogo publico de ejemplares digitales.
 * Solo muestra textos activos, de un tipo digital (TIPOS.SW = 1) y con PDF
 * cargado. Reutiliza la carga de autores, area, editorial y tipo de TextoService.
 */
@Service
public class CatalogoService {

    private static final int TAMANIO_PAGINA = 15;

    private final TextoService textoService;
    private final AutorRepo autorRepo;
    private final AreaRepo areaRepo;
    private final EditorialRepo editorialRepo;
    private final TipoRepo tipoRepo;

    public CatalogoService(TextoService textoService, AutorRepo autorRepo,
                           AreaRepo areaRepo, EditorialRepo editorialRepo, TipoRepo tipoRepo) {
        this.textoService = textoService;
        this.autorRepo = autorRepo;
        this.areaRepo = areaRepo;
        this.editorialRepo = editorialRepo;
        this.tipoRepo = tipoRepo;
    }

    public record AutorVista(Integer coda, String nombre) {
    }

    public record TextoDigitalVista(Integer codt, String titulo, String resumen,
                                    String isbn, Integer edicion, LocalDate fechapub,
                                    Integer coda, String area, Integer code, String editorial,
                                    Integer codtipo, String tipo, String docum,
                                    List<AutorVista> autores) {
    }

    public record OpcionVista(Integer codigo, String nombre) {
    }

    @Transactional(readOnly = true)
    public Map<String, Object> buscar(String busqueda, Integer area, Integer editorial,
                                      Integer tipo, Integer autor, int pagina) {
        if (pagina < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pagina invalida");
        }
        String filtro = normalizar(busqueda);
        List<TextoE> encontrados = new ArrayList<>();
        for (TextoE texto : textoService.listarDigitales()) {
            if (area != null && area != 0 && !area.equals(texto.getArea().getCoda())) continue;
            if (editorial != null && editorial != 0
                    && !editorial.equals(texto.getEditorial().getCode())) continue;
            if (tipo != null && tipo != 0 && !tipo.equals(texto.getCodtipo())) continue;
            if (autor != null && autor != 0
                    && (texto.getAutoresCodigos() == null
                        || !texto.getAutoresCodigos().contains(autor))) continue;

            if (!filtro.isEmpty()) {
                boolean coincide = normalizar(texto.getTitulo()).contains(filtro)
                        || normalizar(texto.getIsbn()).contains(filtro);
                if (!coincide) {
                    for (AutorVista nombreAutor : autoresDe(texto)) {
                        if (normalizar(nombreAutor.nombre()).contains(filtro)) {
                            coincide = true;
                            break;
                        }
                    }
                }
                if (!coincide) continue;
            }
            encontrados.add(texto);
        }
        encontrados.sort(Comparator.comparing(TextoE::getCodt).reversed());

        int total = encontrados.size();
        int paginas = Math.max(1, (total + TAMANIO_PAGINA - 1) / TAMANIO_PAGINA);
        int inicio = (int) Math.min((long) pagina * TAMANIO_PAGINA, total);
        int fin = Math.min(inicio + TAMANIO_PAGINA, total);

        List<TextoDigitalVista> contenido = encontrados.subList(inicio, fin).stream()
                .map(this::vista).toList();

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("content", contenido);
        respuesta.put("totalElements", total);
        respuesta.put("totalPages", paginas);
        respuesta.put("number", pagina);
        respuesta.put("size", TAMANIO_PAGINA);
        respuesta.put("first", pagina == 0);
        respuesta.put("last", pagina >= paginas - 1);
        return respuesta;
    }

    @Transactional(readOnly = true)
    public TextoDigitalVista obtener(Integer codt) {
        TextoE texto = textoService.obtenerPorId(codt).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El ejemplar digital no existe"));
        if (!esDigital(texto)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "El ejemplar no esta disponible en formato digital");
        }
        return vista(texto);
    }

    @Transactional(readOnly = true)
    public Resource descargar(Integer codt) {
        TextoE texto = textoService.obtenerPorId(codt).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El ejemplar digital no existe"));
        if (!esDigital(texto)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "El ejemplar no esta disponible en formato digital");
        }
        return textoService.descargarDocumento(codt);
    }

    // Opciones para los combos de filtros de la pantalla publica B-20.
    @Transactional(readOnly = true)
    public Map<String, Object> filtros() {
        List<OpcionVista> areas = areaRepo.findAll().stream()
                .filter(a -> Integer.valueOf(1).equals(a.getEstado()))
                .sorted(Comparator.comparing(AreaE::getNombre, String.CASE_INSENSITIVE_ORDER))
                .map(a -> new OpcionVista(a.getCoda(), a.getNombre())).toList();
        List<OpcionVista> editoriales = editorialRepo.findAll().stream()
                .filter(e -> Integer.valueOf(1).equals(e.getEstado()))
                .sorted(Comparator.comparing(EditorialE::getNombre, String.CASE_INSENSITIVE_ORDER))
                .map(e -> new OpcionVista(e.getCode(), e.getNombre())).toList();
        List<OpcionVista> tipos = tipoRepo.findAll().stream()
                .filter(t -> Integer.valueOf(1).equals(t.getEstado())
                        && Integer.valueOf(1).equals(t.getSw()))
                .sorted(Comparator.comparing(TipoE::getNombre, String.CASE_INSENSITIVE_ORDER))
                .map(t -> new OpcionVista(t.getCodtipo(), t.getNombre())).toList();

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("areas", areas);
        respuesta.put("editoriales", editoriales);
        respuesta.put("tipos", tipos);
        return respuesta;
    }

    private boolean esDigital(TextoE texto) {
        return Integer.valueOf(1).equals(texto.getEstado())
                && texto.getArea() != null && Integer.valueOf(1).equals(texto.getArea().getEstado())
                && texto.getEditorial() != null && Integer.valueOf(1).equals(texto.getEditorial().getEstado())
                && texto.getTipo() != null
                && Integer.valueOf(1).equals(texto.getTipo().getEstado())
                && Integer.valueOf(1).equals(texto.getTipo().getSw())
                && texto.getDocum() != null && !texto.getDocum().isBlank();
    }

    private TextoDigitalVista vista(TextoE texto) {
        return new TextoDigitalVista(
                texto.getCodt(), texto.getTitulo(), texto.getResumen(), texto.getIsbn(),
                texto.getEdicion(), texto.getFechapub(),
                texto.getArea() == null ? null : texto.getArea().getCoda(),
                texto.getArea() == null ? null : texto.getArea().getNombre(),
                texto.getEditorial() == null ? null : texto.getEditorial().getCode(),
                texto.getEditorial() == null ? null : texto.getEditorial().getNombre(),
                texto.getCodtipo(),
                texto.getTipo() == null ? null : texto.getTipo().getNombre(),
                texto.getDocum(), autoresDe(texto));
    }

    private List<AutorVista> autoresDe(TextoE texto) {
        List<AutorVista> autores = new ArrayList<>();
        if (texto.getAutoresCodigos() == null) return autores;
        for (Integer coda : texto.getAutoresCodigos()) {
            autorRepo.findById(coda).ifPresent(autor ->
                    autores.add(new AutorVista(autor.getCoda(), nombreAutor(autor))));
        }
        autores.sort(Comparator.comparing(AutorVista::nombre, String.CASE_INSENSITIVE_ORDER));
        return autores;
    }

    private String nombreAutor(AutorE autor) {
        List<String> partes = new ArrayList<>();
        if (autor.getNombre() != null) partes.add(autor.getNombre());
        if (autor.getAp() != null) partes.add(autor.getAp());
        if (autor.getAm() != null) partes.add(autor.getAm());
        return String.join(" ", partes).trim();
    }

    private String normalizar(String texto) {
        String valor = texto == null ? "" : texto;
        return Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .trim().replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }
}
