package com.proyecto.taller1.controller;

import com.proyecto.taller1.model.Telefono;
import com.proyecto.taller1.service.TelefonoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/telefonos")
@RequiredArgsConstructor
public class TelefonoController {

    private final TelefonoService telefonoService;

    @GetMapping("/persona/{codper}")
    public ResponseEntity<List<Telefono>> listarPorPersona(@PathVariable Integer codper) {
        return ResponseEntity.ok(telefonoService.listarPorPersona(codper));
    }

    @PostMapping("/persona/{codper}")
    public ResponseEntity<Telefono> agregarTelefono(
            @PathVariable Integer codper,
            @RequestParam String numero) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(telefonoService.guardar(codper, numero));
    }

    @DeleteMapping("/persona/{codper}")
    public ResponseEntity<Void> eliminarTelefono(
            @PathVariable Integer codper,
            @RequestParam String numero) {
        telefonoService.eliminar(codper, numero);
        return ResponseEntity.noContent().build();
    }
}