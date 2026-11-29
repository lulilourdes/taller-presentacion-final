package com.proyecto.taller1.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.taller1.model.PersonaE;
import com.proyecto.taller1.model.UsuarioE;
import com.proyecto.taller1.model.Dto.AccesoAsignarDTO;
import com.proyecto.taller1.model.Dto.AccesoModificarDTO;
import com.proyecto.taller1.repository.PersonaRepo;
import com.proyecto.taller1.repository.UsuarioRepo;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioRepo usuarioRepo;
    private final PersonaRepo personaRepo;
    private final PasswordEncoder passwordEncoder;

    // B-4.5: ASIGNAR DATOS DE ACCESO
    @PostMapping("/asignar-acceso")
    public ResponseEntity<Map<String, String>> asignarAcceso(@Valid @RequestBody AccesoAsignarDTO dto) {
        Map<String, String> response = new HashMap<>();

        Integer codper = dto.getCodper();
        String login = dto.getLogin();
        String passwd = dto.getPasswd();
        String repetirPasswd = dto.getRepetirPasswd();
        
        // Verificar que la persona existe
        if (codper == null || !personaRepo.existsById(codper)) {
            response.put("error", "La persona seleccionada no existe.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Verificar que ya no tenga usuario asignado
        if (usuarioRepo.existsByPersonaCodper(codper)) {
            response.put("error", "Esta persona ya tiene credenciales de acceso asignadas.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Verificar que el login no esté registrado
        if (usuarioRepo.existsByLogin(login)) {
            response.put("error", "El nombre de usuario ya está registrado.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Verificar que las contraseñas coincidan
        if (!passwd.equals(repetirPasswd)) {
            response.put("error", "Las contraseñas no coinciden.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Obtener la persona
        PersonaE persona = personaRepo.findById(codper).orElse(null);

        // Crear el usuario
        UsuarioE nuevoUsuario = UsuarioE.builder()
                .login(login)
                .passwd(passwordEncoder.encode(passwd))
                .estado(1)
                .persona(persona)
                .roles(Collections.emptyList())
                .build();

        usuarioRepo.save(nuevoUsuario);

        response.put("message", "Credenciales de acceso asignadas correctamente.");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // B-4.6: MODIFICAR DATOS DE ACCESO
    @PutMapping("/modificar-acceso")
    public ResponseEntity<Map<String, String>> modificarAcceso(@Valid @RequestBody AccesoModificarDTO dto) {
        Map<String, String> response = new HashMap<>();

        String login = dto.getLogin();
        String passwd = dto.getPasswd();
        String repetirPasswd = dto.getRepetirPasswd();
        Integer codper = dto.getCodper();
        
        // Verificar que las contraseñas coincidan
        if (!passwd.equals(repetirPasswd)) {
            response.put("error", "Las contraseñas no coinciden.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Buscar el usuario por login (viene del formulario, puede estar bloqueado)
        UsuarioE usuario = usuarioRepo.findByLogin(login)
                .orElse(null);

        if (usuario == null) {
            response.put("error", "No se encontró el usuario para esta persona.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Verificar que el usuario pertenezca a la persona indicada
        if (usuario.getPersona() == null || !usuario.getPersona().getCodper().equals(codper)) {
            response.put("error", "No coincide el usuario con la persona seleccionada.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Actualizar solo la contraseña
        usuario.setPasswd(passwordEncoder.encode(passwd));
        usuarioRepo.save(usuario);

        response.put("message", "Contraseña actualizada correctamente.");
        return ResponseEntity.ok(response);
    }
}
