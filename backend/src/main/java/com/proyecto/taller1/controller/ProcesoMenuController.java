package com.proyecto.taller1.controller;

import com.proyecto.taller1.service.ProcesoMenuService;
import com.proyecto.taller1.service.ProcesoMenuService.ProcesoVista;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * B-17. Asignar procesos a un menu.
 * El menu se selecciona con GET /api/menus/buscar (paginado de 10).
 */
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/menus/{codm}/procesos")
public class ProcesoMenuController {

    private final ProcesoMenuService service;

    public ProcesoMenuController(ProcesoMenuService service) {
        this.service = service;
    }

    // GET /api/menus/3/procesos?nombre=&situacion=TODOS&pagina=0
    // situacion: SI = solo asignados, NO = solo no asignados, TODOS = ambos.
    @GetMapping
    public Map<String, Object> listar(@PathVariable Integer codm,
                                      @RequestParam(defaultValue = "") String nombre,
                                      @RequestParam(defaultValue = "TODOS") String situacion,
                                      @RequestParam(defaultValue = "0") int pagina) {
        return service.listar(codm, nombre, situacion, pagina);
    }

    // PUT /api/menus/3/procesos/5?asignado=true
    // Cada check del frontend guarda o elimina la fila de MEPRO.
    @PutMapping("/{codp}")
    public ProcesoVista asignar(@PathVariable Integer codm,
                                @PathVariable Integer codp,
                                @RequestParam(defaultValue = "true") boolean asignado) {
        return service.asignar(codm, codp, asignado);
    }
}
