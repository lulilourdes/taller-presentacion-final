package com.proyecto.taller1.service;

import com.proyecto.taller1.model.MenuE;
import com.proyecto.taller1.repository.MenuRepo;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.text.Normalizer;
import java.util.*;

@Service
public class MenuService {
    private final MenuRepo repo;
    private final JdbcTemplate jdbc;

    public MenuService(MenuRepo repo, JdbcTemplate jdbc) {
        this.repo = repo;
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public List<MenuE> listarTodos() { return repo.findAll().stream()
        .sorted(Comparator.comparing(MenuE::getCodm)).toList(); }

    @Transactional(readOnly = true)
    public List<MenuE> listarActivos() { return listarTodos().stream()
        .filter(m -> Integer.valueOf(1).equals(m.getEstado())).toList(); }

    @Transactional(readOnly = true)
    public List<MenuE> listarBajas() { return listarTodos().stream()
        .filter(m -> Integer.valueOf(0).equals(m.getEstado())).toList(); }

    @Transactional(readOnly = true)
    public MenuE obtenerPorId(Integer codm) { return buscarObligatorio(codm); }

    private MenuE buscarObligatorio(Integer codm) {
        return repo.findById(codm).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "El menu no existe"));
    }

    private String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe ingresar el nombre del menu");
        }
        String limpio = nombre.trim().replaceAll("\\s+", " ");
        if (limpio.length() > 40) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre no debe superar 40 caracteres");
        }
        return limpio;
    }

    private void comprobarDuplicado(String nombre, Integer excluir) {
        repo.findByNombreIgnoreCase(nombre).ifPresent(actual -> {
            if (!actual.getCodm().equals(excluir)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un menu con ese nombre");
            }
        });
    }

    @Transactional
    public synchronized MenuE guardar(MenuE datos) {
        if (datos == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie datos del menu");
        String nombre = validarNombre(datos.getNombre());
        comprobarDuplicado(nombre, null);
        Integer ultimo = repo.obtenerUltimoCodigo();
        MenuE nuevo = new MenuE();
        nuevo.setCodm((ultimo == null ? 0 : ultimo) + 1);
        nuevo.setNombre(nombre);
        nuevo.setEstado(1);
        return repo.save(nuevo);
    }

    @Transactional
    public MenuE actualizar(Integer codm, MenuE datos) {
        if (datos == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie datos del menu");
        MenuE actual = buscarObligatorio(codm);
        String nombre = validarNombre(datos.getNombre());
        comprobarDuplicado(nombre, codm);
        actual.setNombre(nombre);
        return repo.save(actual);
    }

    @Transactional
    public MenuE eliminar(Integer codm) {
        MenuE menu = buscarObligatorio(codm);
        if (menu.getEstado() == 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "El menu ya esta dado de baja");
        menu.setEstado(0);
        return repo.save(menu);
    }

    @Transactional
    public MenuE habilitar(Integer codm) {
        MenuE menu = buscarObligatorio(codm);
        if (menu.getEstado() == 1) throw new ResponseStatusException(HttpStatus.CONFLICT, "El menu ya esta activo");
        menu.setEstado(1);
        return repo.save(menu);
    }

    private String normalizar(String s) {
        String base = Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD);
        return base.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> buscar(String nombre, String estado, int pagina) {
        if (pagina < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pagina invalida");
        String opcion = estado == null ? "TODOS" : estado.toUpperCase(Locale.ROOT);
        if (!List.of("TODOS", "ACTIVOS", "BAJAS").contains(opcion))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado invalido");
        String filtro = normalizar(nombre);
        List<MenuE> lista = listarTodos().stream().filter(m ->
            normalizar(m.getNombre()).contains(filtro) &&
            (opcion.equals("TODOS") || (opcion.equals("ACTIVOS") && m.getEstado() == 1) ||
             (opcion.equals("BAJAS") && m.getEstado() == 0)))
            .toList();
        int inicio = (int) Math.min((long) pagina * 10, lista.size());
        int fin = Math.min(inicio + 10, lista.size());
        return Map.of(
            "content", lista.subList(inicio, fin),
            "totalElements", lista.size(),
            "totalPages", (lista.size() + 9) / 10,
            "number", pagina,
            "size", 10,
            "first", pagina == 0,
            "last", fin >= lista.size()
        );
    }

    // Compatibilidad con el sidebar dinamico: obtiene menus activos de un rol
    // y sus procesos activos a traves de ROLME y MEPRO.
    @Transactional(readOnly = true)
    public List<MenuE> listarPorRol(Long codr) {
        List<Integer> codigos = jdbc.queryForList(
            "SELECT m.codm FROM menus m JOIN rolme rm ON rm.codm = m.codm " +
            "WHERE rm.codr = ? AND m.estado = 1 ORDER BY m.codm", Integer.class, codr);
        List<MenuE> salida = new ArrayList<>();
        for (Integer codm : codigos) {
            repo.findById(codm).ifPresent(menu -> {
                List<Map<String, Object>> procesos = jdbc.queryForList(
                    "SELECT p.codp, p.nombre, p.enlace, p.estado " +
                    "FROM procesos p JOIN mepro mp ON mp.codp = p.codp " +
                    "WHERE mp.codm = ? AND p.estado = 1 ORDER BY p.codp", codm);
                menu.setProcesos(procesos);
                salida.add(menu);
            });
        }
        return salida;
    }
}
