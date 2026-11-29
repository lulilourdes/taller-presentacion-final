package com.proyecto.taller1.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List; 

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.taller1.service.PrestamoService;
import com.proyecto.taller1.model.PersonaE;
import com.proyecto.taller1.model.Roles;
import com.proyecto.taller1.model.UsuarioE;
import com.proyecto.taller1.model.Dto.AuthResponseDTO;
import com.proyecto.taller1.model.Dto.LoginRequestDTO;
import com.proyecto.taller1.model.Dto.RegisterRequestDTO;
import com.proyecto.taller1.repository.PersonaRepo;
import com.proyecto.taller1.repository.UsuarioRepo;
import com.proyecto.taller1.security.jwt.JwtUtils;


import jakarta.validation.Valid;

@RestController
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuarioRepo usuarioRepo;

    @Autowired
    private PersonaRepo personaRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private PrestamoService prestamoService;

    public PrestamoService getPrestamoService() {
		return prestamoService;
	}
	public void setPrestamoService(PrestamoService prestamoService) {
		this.prestamoService = prestamoService;
	}
	@PostMapping("/api/auth/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginDTO) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
            );

            UsuarioE usuario = usuarioRepo.findByLogin(loginDTO.getUsername()).orElse(null);

            String token = jwtUtils.generateToken(authentication.getName());
            long cantidadPrestamos =
                    prestamoService.contarPrestamosPorUsuario(
                            authentication.getName()
                    );
            String fechaActual = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            String nombrePersona = (usuario != null && usuario.getPersona() != null)
                    ? usuario.getPersona().getNombre()
                    : loginDTO.getUsername();

            // Obtener la List de roles del usuario
            List<Roles> listaRoles = (usuario != null && usuario.getRoles() != null) 
                    ? usuario.getRoles() 
                    : Collections.emptyList();


				AuthResponseDTO response = AuthResponseDTO.builder()
				        .login(authentication.getName())
				        .message("Inicio de sesión exitoso.")
				        .token(token)
				        .status(true)
				        .usuario(nombrePersona)
				        .fecha(fechaActual)
				        .roles(listaRoles)
				        .cantidadPrestamos(cantidadPrestamos)
				        .build();

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            AuthResponseDTO response = AuthResponseDTO.builder()
                    .message("Usuario o contraseña incorrectos.")
                    .status(false)
                    .build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }
    @PostMapping("/api/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO registerDTO) {
        if (usuarioRepo.existsByLogin(registerDTO.getUsername())) {
            AuthResponseDTO response = AuthResponseDTO.builder()
                    .message("El nombre de usuario ya está registrado.")
                    .status(false)
                    .build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // 1. Obtener el ID asignado manualmente
        Integer nuevoCodper = personaRepo.obtenerSiguienteCodper();

        // 2. Crear la persona con el nuevo ID
        PersonaE persona = personaRepo.save(PersonaE.builder()
                .codper(nuevoCodper) // <--- Cambio aquí
                .nombre(registerDTO.getNombreCompleto())
                .genero("M")
                .tipoper("U")
                .estado(1)
                .build());

        UsuarioE nuevoUsuario = usuarioRepo.save(UsuarioE.builder()
                .login(registerDTO.getUsername())
                .passwd(passwordEncoder.encode(registerDTO.getPassword()))
                .estado(1)
                .persona(persona)
                .roles(Collections.emptyList())
                .build());

        String token = jwtUtils.generateToken(nuevoUsuario.getLogin());
        String fechaActual = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        List<Roles> listaRoles = (nuevoUsuario.getRoles() != null) 
                ? nuevoUsuario.getRoles() 
                : Collections.emptyList();

        AuthResponseDTO response = AuthResponseDTO.builder()
                .login(nuevoUsuario.getLogin())
                .message("Usuario registrado con éxito.")
                .token(token)
                .status(true)
                .usuario(persona.getNombre())
                .fecha(fechaActual)
                .roles(listaRoles)
                .cantidadPrestamos(0L)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}