package com.proyecto.taller1.controller;

import com.proyecto.taller1.model.Roles;
import com.proyecto.taller1.service.RolService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RolesController {

    private final RolService rolService;

    @GetMapping
    public ResponseEntity<List<Roles>> listarTodos() {
        return ResponseEntity.ok(rolService.listarTodos());
    }

    @GetMapping("/activos")
    public ResponseEntity<List<Roles>> listarActivos() {
        return ResponseEntity.ok(rolService.listarActivos());
    }

    @GetMapping("/bajas")
    public ResponseEntity<List<Roles>> listarBajas() {
        return ResponseEntity.ok(rolService.listarBajas());
    }

    @GetMapping("/buscar")
    public ResponseEntity<Map<String, Object>> buscar(
            @RequestParam(defaultValue = "") String nombre,
            @RequestParam(defaultValue = "TODOS") String estado,
            @RequestParam(defaultValue = "0") int pagina) {
        return ResponseEntity.ok(rolService.buscar(nombre, estado, pagina));
    }

    @GetMapping("/{codr}")
    public ResponseEntity<Roles> obtenerPorId(@PathVariable Long codr) {
        return ResponseEntity.ok(rolService.obtenerPorId(codr));
    }

    @PostMapping
    public ResponseEntity<Roles> guardar(@RequestBody Roles rol) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rolService.guardar(rol));
    }

    @PutMapping("/{codr}")
    public ResponseEntity<Roles> actualizar(@PathVariable Long codr, @RequestBody Roles rol) {
        return ResponseEntity.ok(rolService.actualizar(codr, rol));
    }

    @PutMapping("/{codr}/eliminar")
    public ResponseEntity<Roles> eliminar(@PathVariable Long codr) {
        return ResponseEntity.ok(rolService.eliminar(codr));
    }

    @PutMapping("/{codr}/habilitar")
    public ResponseEntity<Roles> habilitar(@PathVariable Long codr) {
        return ResponseEntity.ok(rolService.habilitar(codr));
    }
}
