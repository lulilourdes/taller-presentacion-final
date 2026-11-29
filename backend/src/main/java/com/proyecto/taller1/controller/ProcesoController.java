package com.proyecto.taller1.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.taller1.model.ProcesoE;
import com.proyecto.taller1.service.ProcesoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/procesos")
@RequiredArgsConstructor
public class ProcesoController {

    private final ProcesoService procesoService;

    @GetMapping
    public ResponseEntity<List<ProcesoE>> listar() {
        return ResponseEntity.ok(
                procesoService.listar()
        );
    }

    @GetMapping("/{codp}")
    public ResponseEntity<ProcesoE> buscar(
            @PathVariable Integer codp) {

        return procesoService.buscarPorId(codp)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ProcesoE> guardar(
            @RequestBody ProcesoE proceso) {

        return ResponseEntity.ok(
                procesoService.guardar(proceso)
        );
    }

    @PutMapping("/{codp}")
    public ResponseEntity<ProcesoE> actualizar(
            @PathVariable Integer codp,
            @RequestBody ProcesoE proceso) {

        return ResponseEntity.ok(
                procesoService.actualizar(codp, proceso)
        );
    }

    @DeleteMapping("/{codp}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Integer codp) {

        procesoService.eliminar(codp);

        return ResponseEntity.noContent().build();
    }
}