package com.proyecto.taller1.service;

import com.proyecto.taller1.model.DevolucionE;
import com.proyecto.taller1.model.MprestamoE;
import com.proyecto.taller1.repository.DevolucionRepo;
import com.proyecto.taller1.repository.PrestamoRepo;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;

@Service
public class DevolucionService {

    private final DevolucionRepo devolucionRepo;
    private final PrestamoRepo prestamoRepo;
    private final JdbcTemplate jdbc;

    public DevolucionService(DevolucionRepo devolucionRepo,
                             PrestamoRepo prestamoRepo,
                             JdbcTemplate jdbc) {
        this.devolucionRepo = devolucionRepo;
        this.prestamoRepo = prestamoRepo;
        this.jdbc = jdbc;
    }

    // Se mantienen los formatos JSON del frontend B-13 anterior.
    public record SolicitudDevolucion(Integer codp, LocalDate fecha, List<Integer> codigosInventario) {}
    public record DetalleVista(Integer codinv, String titulo, Integer estado) {}
    public record PrestamoVista(Integer codp, LocalDate fecha, LocalDate fini, LocalDate ffin,
                               Integer tipopres, Integer estado, Integer ci, String estudiante,
                               List<DetalleVista> detalles, Integer pendientes, Integer devueltos) {}
    public record DevolucionVista(Integer codd, LocalDate fecha, Integer estado,
                                 String login, Integer codp, List<DetalleVista> detalles) {}

    private ResponseStatusException fallo(HttpStatus estado, String mensaje) {
        return new ResponseStatusException(estado, mensaje);
    }

    private String loginActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getName() == null ||
                auth.getName().isBlank() || "anonymousUser".equals(auth.getName())) {
            throw fallo(HttpStatus.UNAUTHORIZED, "Debe iniciar sesion");
        }
        String login = auth.getName();
        if (login.length() > 15) throw fallo(HttpStatus.BAD_REQUEST, "El login excede 15 caracteres");
        return login;
    }

    private String estudiante(Integer ci) {
        List<String> nombres = jdbc.query(
            "SELECT p.nombre, p.ap, p.am FROM datos d " +
            "JOIN personas p ON p.codper = d.codper WHERE d.ci = ?",
            (rs, i) -> String.join(" ", Arrays.asList(
                rs.getString("nombre"), rs.getString("ap"), rs.getString("am"))
                .stream().filter(s -> s != null && !s.isBlank()).toList()), ci);
        return nombres.isEmpty() ? "CI " + ci : nombres.get(0);
    }

    private List<DetalleVista> detallePrestamo(Integer codp) {
        return jdbc.query(
            "SELECT d.codinv, t.titulo, d.estado FROM dprestamo d " +
            "JOIN ejemplares e ON e.codinv = d.codinv " +
            "JOIN textos t ON t.codt = e.codt " +
            "WHERE d.codp = ? ORDER BY d.codinv",
            (rs, i) -> new DetalleVista(rs.getInt("codinv"),
                rs.getString("titulo"), rs.getInt("estado")), codp);
    }

    private PrestamoVista vistaPrestamo(MprestamoE p) {
        List<DetalleVista> detalles = detallePrestamo(p.getCodp());
        int pendientes = (int) detalles.stream().filter(d -> d.estado() == 1).count();
        return new PrestamoVista(p.getCodp(), p.getFecha(), p.getFini(), p.getFfin(),
            p.getTipopres(), p.getEstado(), p.getCi(), estudiante(p.getCi()),
            detalles, pendientes, detalles.size() - pendientes);
    }

    @Transactional(readOnly = true)
    public List<PrestamoVista> listarPrestamos(LocalDate desde, LocalDate hasta,
                                              String nombre, Integer codinv, String situacion) {
        if (desde != null && hasta != null && desde.isAfter(hasta))
            throw fallo(HttpStatus.BAD_REQUEST, "La fecha inicial es posterior a la final");
        if (situacion != null && !situacion.isBlank() &&
                !situacion.equalsIgnoreCase("PRESTADOS") && !situacion.equalsIgnoreCase("DEVUELTOS"))
            throw fallo(HttpStatus.BAD_REQUEST, "Situacion no valida");
        String filtro = nombre == null ? "" : nombre.strip().toLowerCase();
        return prestamoRepo.findAll().stream()
            .filter(p -> desde == null || !p.getFecha().isBefore(desde))
            .filter(p -> hasta == null || !p.getFecha().isAfter(hasta))
            .map(this::vistaPrestamo)
            .filter(p -> filtro.isEmpty() || p.estudiante().toLowerCase().contains(filtro)
                || String.valueOf(p.ci()).contains(filtro))
            .filter(p -> codinv == null || p.detalles().stream().anyMatch(d -> codinv.equals(d.codinv())))
            .filter(p -> "DEVUELTOS".equalsIgnoreCase(situacion) ? p.devueltos() > 0 :
                ("PRESTADOS".equalsIgnoreCase(situacion) ? p.estado() == 1 && p.pendientes() > 0 : true))
            .sorted(Comparator.comparing(PrestamoVista::codp).reversed()).toList();
    }

    @Transactional(readOnly = true)
    public PrestamoVista obtenerPrestamo(Integer codp) {
        MprestamoE p = prestamoRepo.findById(codp)
            .orElseThrow(() -> fallo(HttpStatus.NOT_FOUND, "Prestamo no encontrado"));
        return vistaPrestamo(p);
    }

    private DevolucionVista vistaDevolucion(DevolucionE d) {
        List<DetalleVista> detalles = jdbc.query(
            "SELECT dd.codinv, t.titulo FROM ddevol dd " +
            "JOIN ejemplares e ON e.codinv = dd.codinv " +
            "JOIN textos t ON t.codt = e.codt WHERE dd.codd = ? ORDER BY dd.codinv",
            (rs, i) -> new DetalleVista(rs.getInt("codinv"), rs.getString("titulo"), 0), d.getCodd());
        return new DevolucionVista(d.getCodd(), d.getFecha(), d.getEstado(),
            d.getLogin(), d.getCodp(), detalles);
    }

    @Transactional(readOnly = true)
    public List<DevolucionVista> listarDevoluciones(Integer codp) {
        List<DevolucionE> lista = codp == null ? devolucionRepo.findAll()
            : devolucionRepo.findByCodpOrderByCoddDesc(codp);
        return lista.stream().map(this::vistaDevolucion)
            .sorted(Comparator.comparing(DevolucionVista::codd).reversed()).toList();
    }

    @Transactional(readOnly = true)
    public DevolucionVista obtenerDevolucion(Integer codd) {
        return vistaDevolucion(devolucionRepo.findById(codd)
            .orElseThrow(() -> fallo(HttpStatus.NOT_FOUND, "Devolucion no encontrada")));
    }

    @Transactional
    public DevolucionVista guardar(SolicitudDevolucion solicitud) {
        if (solicitud == null || solicitud.codp() == null || solicitud.fecha() == null ||
                solicitud.codigosInventario() == null || solicitud.codigosInventario().isEmpty()) {
            throw fallo(HttpStatus.BAD_REQUEST, "Indique prestamo, fecha y ejemplares a devolver");
        }
        if (solicitud.fecha().isAfter(LocalDate.now()))
            throw fallo(HttpStatus.BAD_REQUEST, "La devolucion no puede tener fecha futura");

        List<Integer> codigos = solicitud.codigosInventario();
        Set<Integer> unicos = new LinkedHashSet<>(codigos);
        if (unicos.contains(null) || codigos.size() != unicos.size())
            throw fallo(HttpStatus.BAD_REQUEST, "Hay numeros de inventario repetidos o vacios");

        // Mantiene bloqueado el prestamo durante el registro y evita devoluciones simultaneas.
        MprestamoE prestamo = prestamoRepo.bloquear(solicitud.codp())
            .orElseThrow(() -> fallo(HttpStatus.NOT_FOUND, "Prestamo no encontrado"));
        if (!Integer.valueOf(1).equals(prestamo.getEstado()))
            throw fallo(HttpStatus.CONFLICT, "No puede devolver ejemplares de un prestamo anulado");
        if (solicitud.fecha().isBefore(prestamo.getFecha()))
            throw fallo(HttpStatus.BAD_REQUEST, "La fecha de devolucion es anterior al prestamo");

        // Validar y bloquear cada ejemplar prestado; no se permite devolver dos veces.
        for (Integer codigo : unicos.stream().sorted().toList()) {
            List<Integer> estados = jdbc.query(
                "SELECT d.estado FROM dprestamo d WHERE d.codp = ? AND d.codinv = ? FOR UPDATE",
                (rs, i) -> rs.getInt("estado"), prestamo.getCodp(), codigo);
            if (estados.isEmpty())
                throw fallo(HttpStatus.BAD_REQUEST, "El ejemplar " + codigo + " no pertenece al prestamo");
            if (estados.get(0) != 1)
                throw fallo(HttpStatus.CONFLICT, "El ejemplar " + codigo + " ya fue devuelto");
            List<Integer> disponibilidad = jdbc.query(
                "SELECT disponible FROM ejemplares WHERE codinv = ? AND estado = 1 FOR UPDATE",
                (rs, i) -> rs.getInt("disponible"), codigo);
            if (disponibilidad.isEmpty() || disponibilidad.get(0) != 0)
                throw fallo(HttpStatus.CONFLICT, "El ejemplar " + codigo + " no figura ocupado y activo");
        }

        // La clave de MDEVOL es manual en el esquema. Bloqueo para asignarla de forma segura.
        jdbc.execute("SELECT pg_advisory_xact_lock(7213001)");
        Integer siguiente = jdbc.queryForObject(
            "SELECT COALESCE(MAX(codd), 0) + 1 FROM mdevol", Integer.class);
        DevolucionE nueva = new DevolucionE(siguiente, solicitud.fecha(), 1,
            loginActual(), prestamo.getCodp());
        devolucionRepo.saveAndFlush(nueva);

        for (Integer codigo : unicos) {
            jdbc.update("INSERT INTO ddevol (codd, codinv) VALUES (?, ?)", siguiente, codigo);
            jdbc.update("UPDATE dprestamo SET estado = 0 WHERE codp = ? AND codinv = ?",
                prestamo.getCodp(), codigo);
            jdbc.update("UPDATE ejemplares SET disponible = 1 WHERE codinv = ?", codigo);
        }
        return vistaDevolucion(nueva);
    }

    // B-14: datos para la pantalla de anulación, sin crear otra entidad ni repositorio.
    public record AnulacionVista(Integer codd, LocalDate fecha, Integer estado,
                                Integer codp, String estudiante, List<DetalleVista> detalles) {}

    @Transactional(readOnly = true)
    public List<AnulacionVista> listarAnulaciones(LocalDate desde, LocalDate hasta,
                                                  String estudianteFiltro, String estadoFiltro) {
        if (desde != null && hasta != null && desde.isAfter(hasta))
            throw fallo(HttpStatus.BAD_REQUEST, "La fecha inicial es posterior a la fecha final");
        String estado = estadoFiltro == null ? "TODOS" : estadoFiltro.strip().toUpperCase(Locale.ROOT);
        if (!Set.of("TODOS", "ACTIVOS", "BAJAS").contains(estado))
            throw fallo(HttpStatus.BAD_REQUEST, "Estado de filtro inválido");
        String busqueda = estudianteFiltro == null ? "" : estudianteFiltro.strip().toLowerCase(Locale.ROOT);
        return devolucionRepo.findAll().stream()
            .filter(d -> desde == null || !d.getFecha().isBefore(desde))
            .filter(d -> hasta == null || !d.getFecha().isAfter(hasta))
            .filter(d -> estado.equals("TODOS") || (estado.equals("ACTIVOS") ?
                 Integer.valueOf(1).equals(d.getEstado()) : Integer.valueOf(0).equals(d.getEstado())))
            .map(d -> {
                MprestamoE prestamo = prestamoRepo.findById(d.getCodp()).orElse(null);
                String nombre = prestamo == null ? "Préstamo " + d.getCodp() : estudiante(prestamo.getCi());
                return new AnulacionVista(d.getCodd(), d.getFecha(), d.getEstado(),
                    d.getCodp(), nombre, vistaDevolucion(d).detalles());
            })
            .filter(d -> busqueda.isEmpty() || d.estudiante().toLowerCase(Locale.ROOT).contains(busqueda))
            .sorted(Comparator.comparing(AnulacionVista::codd).reversed()).toList();
    }

    // B-14: anular una devolución sin borrar su historial.
    // Se conserva DDEVOL para auditoría y se revierte DPRESTAMO y EJEMPLARES.
    @Transactional
    public DevolucionVista anular(Integer codd) {
        // Sin alterar el estado de una devolución inexistente.
        DevolucionE inicial = devolucionRepo.findById(codd)
            .orElseThrow(() -> fallo(HttpStatus.NOT_FOUND, "Devolución no encontrada"));
        // La misma cerradura de Préstamos usada por B-12/B-13 evita carreras entre operaciones.
        MprestamoE prestamo = prestamoRepo.bloquear(inicial.getCodp())
            .orElseThrow(() -> fallo(HttpStatus.CONFLICT, "El préstamo asociado no existe"));
        DevolucionE devolucion = devolucionRepo.findById(codd)
            .orElseThrow(() -> fallo(HttpStatus.NOT_FOUND, "Devolución no encontrada"));
        if (!Integer.valueOf(1).equals(devolucion.getEstado()))
            throw fallo(HttpStatus.CONFLICT, "La devolución ya está anulada");
        if (!Integer.valueOf(1).equals(prestamo.getEstado()))
            throw fallo(HttpStatus.CONFLICT, "No se puede anular una devolución de un préstamo anulado");
        List<Integer> inventarios = jdbc.queryForList(
            "SELECT codinv FROM ddevol WHERE codd = ? ORDER BY codinv", Integer.class, codd);
        if (inventarios.isEmpty())
            throw fallo(HttpStatus.CONFLICT, "La devolución no tiene ejemplares vinculados");

        // Validar todo ANTES de modificar algo. Los ejemplares deben seguir libres;
        // si fueron prestados nuevamente, la anulación quedará bloqueada.
        for (Integer codinv : inventarios) {
            List<Integer> estados = jdbc.query(
                "SELECT estado FROM dprestamo WHERE codp = ? AND codinv = ? FOR UPDATE",
                (rs, i) -> rs.getInt(1), prestamo.getCodp(), codinv);
            if (estados.size() != 1 || estados.get(0) != 0)
                throw fallo(HttpStatus.CONFLICT, "El ejemplar " + codinv + " no figura devuelto en ese préstamo");
            List<Integer> disponibles = jdbc.query(
                "SELECT disponible FROM ejemplares WHERE codinv = ? AND estado = 1 FOR UPDATE",
                (rs, i) -> rs.getInt(1), codinv);
            if (disponibles.size() != 1 || disponibles.get(0) != 1)
                throw fallo(HttpStatus.CONFLICT,
                    "El ejemplar " + codinv + " ya no está libre. No se puede anular esta devolución");
            Integer otros = jdbc.queryForObject(
                "SELECT COUNT(*) FROM ddevol dd JOIN mdevol m ON m.codd = dd.codd " +
                "WHERE m.codp = ? AND dd.codinv = ? AND m.estado = 1 AND m.codd <> ?",
                Integer.class, prestamo.getCodp(), codinv, codd);
            if (otros != null && otros > 0)
                throw fallo(HttpStatus.CONFLICT, "Existen otras devoluciones activas del ejemplar " + codinv);
        }
        for (Integer codinv : inventarios) {
            int filas1 = jdbc.update("UPDATE dprestamo SET estado = 1 WHERE codp = ? AND codinv = ? AND estado = 0",
                prestamo.getCodp(), codinv);
            int filas2 = jdbc.update("UPDATE ejemplares SET disponible = 0 WHERE codinv = ? AND disponible = 1",
                codinv);
            if (filas1 != 1 || filas2 != 1)
                throw fallo(HttpStatus.CONFLICT, "La disponibilidad cambió durante la anulación");
        }
        devolucion.setEstado(0);
        devolucionRepo.saveAndFlush(devolucion);
        return vistaDevolucion(devolucion);
    }

}
