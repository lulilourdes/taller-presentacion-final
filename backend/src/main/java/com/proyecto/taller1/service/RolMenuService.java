package com.proyecto.taller1.service;

import com.proyecto.taller1.model.MenuE;
import com.proyecto.taller1.model.Roles;
import com.proyecto.taller1.repository.MenuRepo;
import com.proyecto.taller1.repository.RolesRepo;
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
 * B-18. Asignacion de MENUS a un ROL mediante la tabla ROLME.
 * Las listas se devuelven paginadas de 10 en 10, con filtro por nombre y
 * por situacion (SI asignados, NO asignados o TODOS).
 */
@Service
public class RolMenuService {

    private static final int TAMANIO_PAGINA = 10;

    private final JdbcTemplate jdbc;
    private final RolesRepo rolesRepo;
    private final MenuRepo menuRepo;

    public RolMenuService(JdbcTemplate jdbc, RolesRepo rolesRepo, MenuRepo menuRepo) {
        this.jdbc = jdbc;
        this.rolesRepo = rolesRepo;
        this.menuRepo = menuRepo;
    }

    public record MenuVista(Integer codm, String nombre, Integer estado, boolean asignado) {
    }

    @Transactional(readOnly = true)
    public Map<String, Object> listar(Long codr, String nombre, String situacion, int pagina) {
        Roles rol = rolesRepo.findById(codr).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El rol no existe"));
        if (pagina < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pagina invalida");
        }
        String filtro = normalizar(nombre);
        String opcion = opcionSituacion(situacion);
        Set<Integer> asignados = new HashSet<>(jdbc.queryForList(
                "SELECT codm FROM rolme WHERE codr = ?", Integer.class, codr));

        List<MenuVista> lista = menuRepo.findAll().stream()
                .filter(m -> normalizar(m.getNombre()).contains(filtro))
                .map(m -> new MenuVista(m.getCodm(), m.getNombre(), m.getEstado(),
                        asignados.contains(m.getCodm())))
                .filter(m -> opcion.equals("TODOS")
                        || (opcion.equals("SI") && m.asignado())
                        || (opcion.equals("NO") && !m.asignado()))
                .sorted(Comparator.comparing(MenuVista::nombre, String.CASE_INSENSITIVE_ORDER))
                .toList();

        return paginar(rol, lista, pagina);
    }

    @Transactional
    public MenuVista asignar(Long codr, Integer codm, boolean asignado) {
        rolesRepo.findById(codr).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El rol no existe"));
        MenuE menu = menuRepo.findById(codm).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El menu no existe"));

        if (asignado) {
            if (!Integer.valueOf(1).equals(menu.getEstado())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "No se puede asignar un menu dado de baja");
            }
            jdbc.update("INSERT INTO rolme (codr, codm) VALUES (?, ?) "
                    + "ON CONFLICT (codr, codm) DO NOTHING", codr, codm);
        } else {
            jdbc.update("DELETE FROM rolme WHERE codr = ? AND codm = ?", codr, codm);
        }

        return new MenuVista(menu.getCodm(), menu.getNombre(), menu.getEstado(), asignado);
    }

    private Map<String, Object> paginar(Roles rol, List<MenuVista> lista, int pagina) {
        int total = lista.size();
        int paginas = Math.max(1, (total + TAMANIO_PAGINA - 1) / TAMANIO_PAGINA);
        int inicio = (int) Math.min((long) pagina * TAMANIO_PAGINA, total);
        int fin = Math.min(inicio + TAMANIO_PAGINA, total);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("rol", Map.of("codr", rol.getCodr(), "nombre", rol.getNombre()));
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
