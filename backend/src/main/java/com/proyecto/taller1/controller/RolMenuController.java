package com.proyecto.taller1.controller;

import com.proyecto.taller1.service.RolMenuService;
import com.proyecto.taller1.service.RolMenuService.MenuVista;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * B-18. Asignar menus a un rol.
 * El rol se selecciona con GET /api/roles/buscar.
 */
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/roles/{codr}/menus")
public class RolMenuController {

    private final RolMenuService service;

    public RolMenuController(RolMenuService service) {
        this.service = service;
    }

    // GET /api/roles/1/menus?nombre=&situacion=TODOS&pagina=0
    @GetMapping
    public Map<String, Object> listar(@PathVariable Long codr,
                                      @RequestParam(defaultValue = "") String nombre,
                                      @RequestParam(defaultValue = "TODOS") String situacion,
                                      @RequestParam(defaultValue = "0") int pagina) {
        return service.listar(codr, nombre, situacion, pagina);
    }

    // PUT /api/roles/1/menus/3?asignado=true
    @PutMapping("/{codm}")
    public MenuVista asignar(@PathVariable Long codr,
                             @PathVariable Integer codm,
                             @RequestParam(defaultValue = "true") boolean asignado) {
        return service.asignar(codr, codm, asignado);
    }
}
