
package com.proyecto.taller1.controller;

import com.proyecto.taller1.model.AutorE;
import com.proyecto.taller1.service.AutorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/autores")
public class AutorController {

    private final AutorService service;

    public AutorController(AutorService service) {
        this.service = service;
    }

    @GetMapping
    public List<AutorE> listarTodos() {
        return service.listarTodos();
    }

    @GetMapping("/activos")
    public List<AutorE> listarActivos() {
        return service.listarActivos();
    }

    @GetMapping("/{coda}")
    public ResponseEntity<AutorE> buscarPorId(
            @PathVariable Integer coda) {

        return service.buscarPorId(coda)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<AutorE> guardar(
            @RequestBody AutorE autor) {

        if (!datosValidos(autor)) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.status(201)
                .body(service.guardar(autor));
    }

    @PutMapping("/{coda}")
    public ResponseEntity<AutorE> actualizar(
            @PathVariable Integer coda,
            @RequestBody AutorE datos) {

        if (!datosValidos(datos)) {
            return ResponseEntity.badRequest().build();
        }

        return service.actualizar(coda, datos)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{coda}/eliminar")
    public ResponseEntity<Void> eliminar(
            @PathVariable Integer coda) {

        return service.eliminar(coda)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PutMapping("/{coda}/habilitar")
    public ResponseEntity<Void> habilitar(
            @PathVariable Integer coda) {

        return service.habilitar(coda)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    private boolean datosValidos(AutorE autor) {
        return autor.getNombre() != null
                && !autor.getNombre().isBlank()
                && autor.getNombre().length() <= 60
                && (autor.getAp() == null || autor.getAp().length() <= 40)
                && (autor.getAm() == null || autor.getAm().length() <= 40)
                && (autor.getGenero() == null
                    || autor.getGenero().matches("[MF]"));
    }
}
