
package com.proyecto.taller1.controller;

import com.proyecto.taller1.model.TipoE;
import com.proyecto.taller1.service.TipoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tipos")
public class TipoController {

    private final TipoService service;

    public TipoController(TipoService service) {
        this.service = service;
    }

    @GetMapping
    public List<TipoE> listarTodos() {
        return service.listarTodos();
    }

    @GetMapping("/activos")
    public List<TipoE> listarActivos() {
        return service.listarActivos();
    }

    @GetMapping("/{codtipo}")
    public ResponseEntity<TipoE> buscarPorId(
            @PathVariable Integer codtipo) {

        return service.buscarPorId(codtipo)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TipoE> guardar(
            @RequestBody TipoE tipo) {

        if (!datosValidos(tipo)) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.status(201)
                .body(service.guardar(tipo));
    }

    @PutMapping("/{codtipo}")
    public ResponseEntity<TipoE> actualizar(
            @PathVariable Integer codtipo,
            @RequestBody TipoE datos) {

        if (!datosValidos(datos)) {
            return ResponseEntity.badRequest().build();
        }

        return service.actualizar(codtipo, datos)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{codtipo}/eliminar")
    public ResponseEntity<Void> eliminar(
            @PathVariable Integer codtipo) {

        return service.eliminar(codtipo)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PutMapping("/{codtipo}/habilitar")
    public ResponseEntity<Void> habilitar(
            @PathVariable Integer codtipo) {

        return service.habilitar(codtipo)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    private boolean datosValidos(TipoE tipo) {
        return tipo.getNombre() != null
                && !tipo.getNombre().isBlank()
                && tipo.getNombre().length() <= 40
                && tipo.getSw() != null
                && (tipo.getSw() == 0 || tipo.getSw() == 1);
    }
}
