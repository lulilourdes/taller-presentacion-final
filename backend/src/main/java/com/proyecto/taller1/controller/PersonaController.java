package com.proyecto.taller1.controller;

import com.proyecto.taller1.model.Dto.PersonaCreateDTO;
import com.proyecto.taller1.model.Dto.PersonaResponseDTO;
import com.proyecto.taller1.service.PersonaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/personas")
@RequiredArgsConstructor
public class PersonaController {

    private final PersonaService personaService;

    @GetMapping
    public List<PersonaResponseDTO> listarTodas() {
        return personaService.listarTodas();
    }

    // POST /personas/foto -> Sube una imagen y devuelve su ruta relativa (uploads/xxx.png)
    @PostMapping("/foto")
    public ResponseEntity<Map<String, String>> subirFoto(@RequestParam("archivo") MultipartFile archivo) {
        Map<String, String> response = new HashMap<>();
        try {
            String ruta = personaService.guardarArchivoFoto(archivo);
            response.put("foto", ruta);
            response.put("url", "/" + ruta);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }


    // POST /personas -> Adicionar Nueva Persona (B-4.1)
    @PostMapping
    public ResponseEntity<PersonaResponseDTO> crearPersona(@RequestBody PersonaCreateDTO dto) {
        PersonaResponseDTO nuevaPersona = personaService.guardarPersona(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaPersona);
    }

    // PUT /personas/{codper} -> Modificar datos de la persona (B-4.2)
    @PutMapping("/{codper}")
    public ResponseEntity<PersonaResponseDTO> actualizarPersona(
            @PathVariable Integer codper,
            @RequestBody PersonaCreateDTO dto) {
        PersonaResponseDTO actualizada = personaService.actualizarPersona(codper, dto);
        return ResponseEntity.ok(actualizada);
    }

    // PATCH /personas/{codper}/estado -> Dar de Baja (B) o Habilitar (H)
    @PatchMapping("/{codper}/estado")
    public ResponseEntity<Void> cambiarEstado(
            @PathVariable Integer codper,
            @RequestParam Integer estado) {
        personaService.cambiarEstado(codper, estado);
        return ResponseEntity.noContent().build();
    }

    // DELETE /personas/{codper} -> Eliminar físicamente (si se requiere)
    @DeleteMapping("/{codper}")
    public ResponseEntity<Void> eliminarPersona(@PathVariable Integer codper) {
        personaService.eliminarPersona(codper);
        return ResponseEntity.noContent().build();
    }
}