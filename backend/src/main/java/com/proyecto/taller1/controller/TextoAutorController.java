package com.proyecto.taller1.controller;

import com.proyecto.taller1.model.AutorE;
import com.proyecto.taller1.service.TextoAutorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/textos")
public class TextoAutorController {
    private final TextoAutorService service;

    public TextoAutorController(TextoAutorService service) {
        this.service = service;
    }

    @GetMapping("/{codt}/autores")
    public ResponseEntity<List<AutorE>> listar(@PathVariable Integer codt) {
        return ResponseEntity.ok(service.listarAutores(codt));
    }

    @PutMapping("/{codt}/autores")
    public ResponseEntity<List<AutorE>> guardar(@PathVariable Integer codt,
                                                   @RequestBody List<Integer> autores) {
        return ResponseEntity.ok(service.guardarAutores(codt, autores));
    }
}
