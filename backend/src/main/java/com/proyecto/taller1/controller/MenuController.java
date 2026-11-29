package com.proyecto.taller1.controller;

import com.proyecto.taller1.model.MenuE;
import com.proyecto.taller1.service.MenuService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/menus")
public class MenuController {
    private final MenuService service;

    public MenuController(MenuService service) { this.service = service; }

    @GetMapping
    public List<MenuE> listar() { return service.listarTodos(); }

    @GetMapping("/activos")
    public List<MenuE> activos() { return service.listarActivos(); }

    @GetMapping("/bajas")
    public List<MenuE> bajas() { return service.listarBajas(); }

    @GetMapping("/buscar")
    public Map<String, Object> buscar(
            @RequestParam(defaultValue = "") String nombre,
            @RequestParam(defaultValue = "TODOS") String estado,
            @RequestParam(defaultValue = "0") int pagina) {
        return service.buscar(nombre, estado, pagina);
    }

    // Se usa solo si el modulo actual consulta los menus por rol en esta URL.
    @GetMapping("/rol/{codr}")
    public List<MenuE> listarPorRol(@PathVariable Long codr) {
        return service.listarPorRol(codr);
    }

    @GetMapping("/{codm}")
    public MenuE obtener(@PathVariable Integer codm) { return service.obtenerPorId(codm); }

    @PostMapping
    public ResponseEntity<MenuE> guardar(@RequestBody MenuE datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.guardar(datos));
    }

    @PutMapping("/{codm}")
    public MenuE actualizar(@PathVariable Integer codm, @RequestBody MenuE datos) {
        return service.actualizar(codm, datos);
    }

    @PutMapping("/{codm}/eliminar")
    public MenuE eliminar(@PathVariable Integer codm) { return service.eliminar(codm); }

    @PutMapping("/{codm}/habilitar")
    public MenuE habilitar(@PathVariable Integer codm) { return service.habilitar(codm); }
}
