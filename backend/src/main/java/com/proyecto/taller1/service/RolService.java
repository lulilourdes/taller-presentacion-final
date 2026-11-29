
package com.proyecto.taller1.service;

import com.proyecto.taller1.model.Roles;
import com.proyecto.taller1.repository.RolesRepo;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RolService {

    private final RolesRepo repo;

    @Transactional(readOnly = true)
    public List<Roles> listarTodos() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public List<Roles> listarActivos() {
        return repo.findByEstado(1);
    }

    @Transactional(readOnly = true)
    public List<Roles> listarBajas() {
        return repo.findByEstado(0);
    }

    @Transactional(readOnly = true)
    public Roles obtenerPorId(Long codr) {
        return repo.findById(codr).orElseThrow(() ->
            new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Rol no encontrado"
            )
        );
    }

    // B-15: Buscar y paginar de 15 en 15
    @Transactional(readOnly = true)
    public Map<String, Object> buscar(
            String nombre, String estado, int pagina) {

        if (pagina < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Pagina no valida"
            );
        }

        String texto = nombre == null
            ? ""
            : nombre.trim().toLowerCase(Locale.ROOT);

        String filtro = estado == null
            ? "TODOS"
            : estado.trim().toUpperCase(Locale.ROOT);

        if (!List.of("TODOS", "ACTIVOS", "BAJAS").contains(filtro)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Estado no valido"
            );
        }

        List<Roles> encontrados = new ArrayList<>();

        for (Roles rol : repo.findAll()) {

            boolean nombreCoincide =
                rol.getNombre() != null &&
                rol.getNombre()
                    .toLowerCase(Locale.ROOT)
                    .contains(texto);

            boolean estadoCoincide =
                filtro.equals("TODOS") ||
                (filtro.equals("ACTIVOS") &&
                    Integer.valueOf(1).equals(rol.getEstado())) ||
                (filtro.equals("BAJAS") &&
                    Integer.valueOf(0).equals(rol.getEstado()));

            if (nombreCoincide && estadoCoincide) {
                encontrados.add(rol);
            }
        }

        encontrados.sort(
            Comparator.comparing(Roles::getCodr)
        );

        int total = encontrados.size();
        int inicio = (int) Math.min((long) pagina * 15L, total);
        int fin = Math.min(inicio + 15, total);
        int totalPaginas = Math.max(1, (total + 14) / 15);

        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("content", encontrados.subList(inicio, fin));
        respuesta.put("totalElements", total);
        respuesta.put("totalPages", totalPaginas);
        respuesta.put("number", pagina);
        respuesta.put("size", 15);
        respuesta.put("first", pagina == 0);
        respuesta.put("last", pagina >= totalPaginas - 1);

        return respuesta;
    }

    // B-15.1: REGISTRAR NUEVO ROL
    @Transactional
    public Roles guardar(Roles datos) {

        String nombre = validarNombre(
            datos == null ? null : datos.getNombre()
        );

        if (repo.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe un rol con ese nombre"
            );
        }

        Roles nuevo = new Roles();

        // PostgreSQL genera CODR automaticamente.
        // No asignar el codigo manualmente.
        nuevo.setNombre(nombre);
        nuevo.setEstado(1);

        return repo.saveAndFlush(nuevo);
    }

    // Compatibilidad con otros componentes
    @Transactional
    public Roles save(Roles rol) {
        return guardar(rol);
    }

    // B-15.2: MODIFICAR ROL
    @Transactional
    public Roles actualizar(Long codr, Roles datos) {

        Roles actual = obtenerPorId(codr);

        String nombre = validarNombre(
            datos == null ? null : datos.getNombre()
        );

        if (repo.existsByNombreIgnoreCaseAndCodrNot(nombre, codr)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe otro rol con ese nombre"
            );
        }

        actual.setNombre(nombre);

        return repo.save(actual);
    }

    // B-15.3: BAJA LOGICA
    @Transactional
    public Roles eliminar(Long codr) {

        Roles rol = obtenerPorId(codr);

        if (Integer.valueOf(0).equals(rol.getEstado())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El rol ya esta dado de baja"
            );
        }

        rol.setEstado(0);

        return repo.save(rol);
    }

    // B-15.4: HABILITAR ROL
    @Transactional
    public Roles habilitar(Long codr) {

        Roles rol = obtenerPorId(codr);

        if (Integer.valueOf(1).equals(rol.getEstado())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El rol ya esta activo"
            );
        }

        rol.setEstado(1);

        return repo.save(rol);
    }

    // VALIDACIONES
    private String validarNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Ingrese el nombre del rol"
            );
        }

        String limpio = nombre.trim().replaceAll("\\s+", " ");

        if (limpio.length() > 40) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El nombre no debe superar 40 caracteres"
            );
        }

        return limpio;
    }
}
