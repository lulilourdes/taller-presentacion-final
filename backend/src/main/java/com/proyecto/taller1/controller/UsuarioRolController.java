package com.proyecto.taller1.controller;

import com.proyecto.taller1.service.UsuarioRolService;
import com.proyecto.taller1.service.UsuarioRolService.RolVista;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * B-19. Asignar roles a un usuario.
 * Se conservan los endpoints existentes de /api/usuarios para B-4.5 y B-4.6.
 */
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/usuarios")
public class UsuarioRolController {

    private final UsuarioRolService service;

    public UsuarioRolController(UsuarioRolService service) {
        this.service = service;
    }

    // GET /api/usuarios/asignacion?nombre=&pagina=0
    // Lista paginada de usuarios (10) para el radio button de B-19.
    @GetMapping("/asignacion")
    public Map<String, Object> listarUsuarios(@RequestParam(defaultValue = "") String nombre,
                                              @RequestParam(defaultValue = "0") int pagina) {
        return service.listarUsuarios(nombre, pagina);
    }

    // GET /api/usuarios/1/roles?nombre=&situacion=TODOS&pagina=0
    // 1 es el LOGIN del usuario (la PK de USUARIOS es texto).
    @GetMapping("/{login}/roles")
    public Map<String, Object> listarRoles(@PathVariable String login,
                                           @RequestParam(defaultValue = "") String nombre,
                                           @RequestParam(defaultValue = "TODOS") String situacion,
                                           @RequestParam(defaultValue = "0") int pagina) {
        return service.listarRoles(login, nombre, situacion, pagina);
    }

    // PUT /api/usuarios/admin/roles/2?asignado=true
    @PutMapping("/{login}/roles/{codr}")
    public RolVista asignar(@PathVariable String login,
                            @PathVariable Long codr,
                            @RequestParam(defaultValue = "true") boolean asignado) {
        return service.asignar(login, codr, asignado);
    }
}
