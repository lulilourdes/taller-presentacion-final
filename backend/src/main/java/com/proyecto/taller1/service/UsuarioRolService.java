package com.proyecto.taller1.service;

import com.proyecto.taller1.model.Roles;
import com.proyecto.taller1.repository.RolesRepo;
import com.proyecto.taller1.repository.UsuarioRepo;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * B-19. Asignacion de ROLES a un USUARIO mediante la tabla ROLUSU.
 * El listado de usuarios y el de roles se devuelven paginados de 10 en 10.
 */
@Service
public class UsuarioRolService {

    private static final int TAMANIO_PAGINA = 10;

    private final JdbcTemplate jdbc;
    private final UsuarioRepo usuarioRepo;
    private final RolesRepo rolesRepo;

    public UsuarioRolService(JdbcTemplate jdbc, UsuarioRepo usuarioRepo, RolesRepo rolesRepo) {
        this.jdbc = jdbc;
        this.usuarioRepo = usuarioRepo;
        this.rolesRepo = rolesRepo;
    }

    public record RolMini(Long codr, String nombre) {
    }

    public record UsuarioVista(String login, String nombre, Integer estado,
                               List<RolMini> roles) {
    }

    public record RolVista(Long codr, String nombre, Integer estado, boolean asignado) {
    }

    // Lista de usuarios para el radio button de B-19, con filtro por nombre/apellidos/login.
    @Transactional(readOnly = true)
    public Map<String, Object> listarUsuarios(String nombre, int pagina) {
        if (pagina < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pagina invalida");
        }
        String filtro = normalizar(nombre);
        // Primero se leen todos los usuarios y despues se consultan sus roles.
        // Asi no se ejecuta otra consulta mientras se recorre el ResultSet.
        List<UsuarioVista> base = jdbc.query("SELECT u.login, u.estado, p.nombre, p.ap, p.am "
                        + "FROM usuarios u JOIN personas p ON p.codper = u.codper "
                        + "ORDER BY u.login",
                (rs, n) -> new UsuarioVista(rs.getString("login"),
                        unir(rs.getString("nombre"), rs.getString("ap"), rs.getString("am")),
                        rs.getInt("estado"), List.of()));

        List<UsuarioVista> lista = base.stream()
                .filter(u -> filtro.isEmpty()
                        || normalizar(u.nombre() + " " + u.login()).contains(filtro))
                .map(u -> new UsuarioVista(u.login(), u.nombre(), u.estado(),
                        rolesDeUsuario(u.login())))
                .sorted(Comparator.comparing(UsuarioVista::nombre, String.CASE_INSENSITIVE_ORDER))
                .toList();
        return paginar(lista, pagina);
    }

    // Roles asignados y no asignados al usuario seleccionado.
    @Transactional(readOnly = true)
    public Map<String, Object> listarRoles(String login, String nombre, String situacion, int pagina) {
        if (!usuarioRepo.existsById(login)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe");
        }
        if (pagina < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pagina invalida");
        }
        String filtro = normalizar(nombre);
        String opcion = opcionSituacion(situacion);
        Set<Long> asignados = new HashSet<>(jdbc.queryForList(
                "SELECT codr FROM rolusu WHERE login = ?", Long.class, login));

        List<RolVista> lista = rolesRepo.findAll().stream()
                .filter(r -> normalizar(r.getNombre()).contains(filtro))
                .map(r -> new RolVista(r.getCodr(), r.getNombre(), r.getEstado(),
                        asignados.contains(r.getCodr())))
                .filter(r -> opcion.equals("TODOS")
                        || (opcion.equals("SI") && r.asignado())
                        || (opcion.equals("NO") && !r.asignado()))
                .sorted(Comparator.comparing(RolVista::nombre, String.CASE_INSENSITIVE_ORDER))
                .toList();

        int total = lista.size();
        int paginas = Math.max(1, (total + TAMANIO_PAGINA - 1) / TAMANIO_PAGINA);
        int inicio = (int) Math.min((long) pagina * TAMANIO_PAGINA, total);
        int fin = Math.min(inicio + TAMANIO_PAGINA, total);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("login", login);
        respuesta.put("content", lista.subList(inicio, fin));
        respuesta.put("totalElements", total);
        respuesta.put("totalPages", paginas);
        respuesta.put("number", pagina);
        respuesta.put("size", TAMANIO_PAGINA);
        respuesta.put("first", pagina == 0);
        respuesta.put("last", pagina >= paginas - 1);
        return respuesta;
    }

    @Transactional
    public RolVista asignar(String login, Long codr, boolean asignado) {
        if (!usuarioRepo.existsById(login)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe");
        }
        Roles rol = rolesRepo.findById(codr).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El rol no existe"));

        if (asignado) {
            if (!Integer.valueOf(1).equals(rol.getEstado())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "No se puede asignar un rol dado de baja");
            }
            jdbc.update("INSERT INTO rolusu (codr, login) VALUES (?, ?) "
                    + "ON CONFLICT (codr, login) DO NOTHING", codr, login);
        } else {
            jdbc.update("DELETE FROM rolusu WHERE codr = ? AND login = ?", codr, login);
        }

        return new RolVista(rol.getCodr(), rol.getNombre(), rol.getEstado(), asignado);
    }

    private List<RolMini> rolesDeUsuario(String login) {
        return jdbc.query("SELECT r.codr, r.nombre FROM roles r "
                        + "JOIN rolusu ru ON ru.codr = r.codr WHERE ru.login = ? "
                        + "ORDER BY r.nombre",
                (rs, n) -> new RolMini(rs.getLong("codr"), rs.getString("nombre")), login);
    }

    private Map<String, Object> paginar(List<UsuarioVista> lista, int pagina) {
        int total = lista.size();
        int paginas = Math.max(1, (total + TAMANIO_PAGINA - 1) / TAMANIO_PAGINA);
        int inicio = (int) Math.min((long) pagina * TAMANIO_PAGINA, total);
        int fin = Math.min(inicio + TAMANIO_PAGINA, total);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("content", lista.subList(inicio, fin));
        respuesta.put("totalElements", total);
        respuesta.put("totalPages", paginas);
        respuesta.put("number", pagina);
        respuesta.put("size", TAMANIO_PAGINA);
        respuesta.put("first", pagina == 0);
        respuesta.put("last", pagina >= paginas - 1);
        return respuesta;
    }

    private String unir(String nombre, String ap, String am) {
        List<String> partes = new ArrayList<>();
        if (nombre != null && !nombre.isBlank()) partes.add(nombre.trim());
        if (ap != null && !ap.isBlank()) partes.add(ap.trim());
        if (am != null && !am.isBlank()) partes.add(am.trim());
        return String.join(" ", partes);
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
