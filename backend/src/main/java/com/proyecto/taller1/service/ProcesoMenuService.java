package com.proyecto.taller1.service;

import com.proyecto.taller1.model.MenuE;
import com.proyecto.taller1.model.ProcesoE;
import com.proyecto.taller1.repository.MenuRepo;
import com.proyecto.taller1.repository.ProcesoRepo;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * B-17. Asignacion de PROCESOS a un MENU mediante la tabla MEPRO.
 * Las listas se devuelven paginadas de 10 en 10, con filtro por nombre y
 * por situacion (SI asignados, NO asignados o TODOS).
 */
@Service
public class ProcesoMenuService {

    private static final int TAMANIO_PAGINA = 10;

    private final JdbcTemplate jdbc;
    private final MenuRepo menuRepo;
    private final ProcesoRepo procesoRepo;

    public ProcesoMenuService(JdbcTemplate jdbc, MenuRepo menuRepo, ProcesoRepo procesoRepo) {
        this.jdbc = jdbc;
        this.menuRepo = menuRepo;
        this.procesoRepo = procesoRepo;
    }

    public record ProcesoVista(Integer codp, String nombre, String enlace,
                               Integer estado, boolean asignado) {
    }

    @Transactional(readOnly = true)
    public Map<String, Object> listar(Integer codm, String nombre, String situacion, int pagina) {
        MenuE menu = menuRepo.findById(codm).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El menu no existe"));
        if (pagina < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pagina invalida");
        }
        String filtro = normalizar(nombre);
        String opcion = opcionSituacion(situacion);
        Set<Integer> asignados = new HashSet<>(jdbc.queryForList(
                "SELECT codp FROM mepro WHERE codm = ?", Integer.class, codm));

        List<ProcesoVista> lista = procesoRepo.findAll().stream()
                .filter(p -> normalizar(p.getNombre()).contains(filtro))
                .map(p -> new ProcesoVista(p.getCodp(), p.getNombre(), p.getEnlace(),
                        p.getEstado(), asignados.contains(p.getCodp())))
                .filter(p -> opcion.equals("TODOS")
                        || (opcion.equals("SI") && p.asignado())
                        || (opcion.equals("NO") && !p.asignado()))
                .sorted(Comparator.comparing(ProcesoVista::nombre, String.CASE_INSENSITIVE_ORDER))
                .toList();

        return paginar(menu, lista, pagina);
    }

    @Transactional
    public ProcesoVista asignar(Integer codm, Integer codp, boolean asignado) {
        menuRepo.findById(codm).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El menu no existe"));
        ProcesoE proceso = procesoRepo.findById(codp).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El proceso no existe"));

        if (asignado) {
            if (!Integer.valueOf(1).equals(proceso.getEstado())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "No se puede asignar un proceso dado de baja");
            }
            jdbc.update("INSERT INTO mepro (codm, codp) VALUES (?, ?) "
                    + "ON CONFLICT (codm, codp) DO NOTHING", codm, codp);
        } else {
            jdbc.update("DELETE FROM mepro WHERE codm = ? AND codp = ?", codm, codp);
        }

        return new ProcesoVista(proceso.getCodp(), proceso.getNombre(),
                proceso.getEnlace(), proceso.getEstado(), asignado);
    }

    private Map<String, Object> paginar(MenuE menu, List<ProcesoVista> lista, int pagina) {
        int total = lista.size();
        int paginas = Math.max(1, (total + TAMANIO_PAGINA - 1) / TAMANIO_PAGINA);
        int inicio = (int) Math.min((long) pagina * TAMANIO_PAGINA, total);
        int fin = Math.min(inicio + TAMANIO_PAGINA, total);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("menu", Map.of("codm", menu.getCodm(), "nombre", menu.getNombre()));
        respuesta.put("content", lista.subList(inicio, fin));
        respuesta.put("totalElements", total);
        respuesta.put("totalPages", paginas);
        respuesta.put("number", pagina);
        respuesta.put("size", TAMANIO_PAGINA);
        respuesta.put("first", pagina == 0);
        respuesta.put("last", pagina >= paginas - 1);
        return respuesta;
    }

    private String opcionSituacion(String situacion) {
        String valor = situacion == null ? "TODOS"
                : situacion.trim().toUpperCase(Locale.ROOT);
        if (valor.equals("TODAS")) valor = "TODOS";
        if (valor.equals("ASIGNADOS")) valor = "SI";
        if (valor.equals("NO-ASIGNADOS")) valor = "NO";
        if (!valor.equals("TODOS") && !valor.equals("SI") && !valor.equals("NO")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Situacion invalida. Use TODOS, SI o NO");
        }
        return valor;
    }

    private String normalizar(String texto) {
        String valor = texto == null ? "" : texto;
        return Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .trim().replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }
}
