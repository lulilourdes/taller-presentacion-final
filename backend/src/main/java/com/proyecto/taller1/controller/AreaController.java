
package com.proyecto.taller1.controller;

import com.proyecto.taller1.model.AreaE;
import com.proyecto.taller1.service.AreaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/areas")
public class AreaController {

    private final AreaService areaService;

    public AreaController(AreaService areaService) {
        this.areaService = areaService;
    }

    @GetMapping
    public List<AreaE> listarTodos() {
        return areaService.listarTodos();
    }

    @GetMapping("/activos")
    public List<AreaE> listarActivos() {
        return areaService.listarActivos();
    }

    @GetMapping("/{coda}")
    public ResponseEntity<AreaE> buscarPorId(
            @PathVariable Integer coda) {

        return areaService.buscarPorId(coda)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<AreaE> guardar(
            @RequestBody AreaE area) {

        if (area.getNombre() == null ||
                area.getNombre().isBlank() ||
                area.getNombre().length() > 40) {
            return ResponseEntity.badRequest().build();
        }

        area.setCoda(null);

        return ResponseEntity.status(201)
                .body(areaService.guardar(area));
    }

    @PutMapping("/{coda}")
    public ResponseEntity<AreaE> actualizar(
            @PathVariable Integer coda,
            @RequestBody AreaE datos) {

        if (datos.getNombre() == null ||
                datos.getNombre().isBlank() ||
                datos.getNombre().length() > 40) {
            return ResponseEntity.badRequest().build();
        }

        return areaService.actualizar(coda, datos)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{coda}/eliminar")
    public ResponseEntity<Void> eliminar(
            @PathVariable Integer coda) {

        return areaService.eliminar(coda)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PutMapping("/{coda}/habilitar")
    public ResponseEntity<Void> habilitar(
            @PathVariable Integer coda) {

        return areaService.habilitar(coda)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
