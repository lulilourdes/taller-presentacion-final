package com.proyecto.taller1.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.taller1.model.DatosE;
import com.proyecto.taller1.service.DatosService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/datos")
@RequiredArgsConstructor
public class DatosController {

    private final DatosService datosService;

    @GetMapping
    public ResponseEntity<List<DatosE>> listar() {
        return ResponseEntity.ok(datosService.listar());
    }

    @GetMapping("/{ci}")
    public ResponseEntity<DatosE> buscar(@PathVariable Integer ci) {

        return datosService.buscarPorId(ci)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DatosE> guardar(@RequestBody DatosE datos) {
        return ResponseEntity.ok(datosService.guardar(datos));
    }

    @PutMapping("/{ci}")
    public ResponseEntity<DatosE> actualizar(
            @PathVariable Integer ci,
            @RequestBody DatosE datos) {

        return ResponseEntity.ok(
                datosService.actualizar(ci, datos)
        );
    }

    @DeleteMapping("/{ci}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer ci) {

        datosService.eliminar(ci);

        return ResponseEntity.noContent().build();
    }
}