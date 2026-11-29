package com.proyecto.taller1.controller;

import com.proyecto.taller1.service.DevolucionService;
import com.proyecto.taller1.service.DevolucionService.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/devoluciones")
public class DevolucionController {
    private final DevolucionService service;

    public DevolucionController(DevolucionService service) { this.service = service; }

    @GetMapping("/prestamos")
    public List<PrestamoVista> listarPrestamos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String estudiante,
            @RequestParam(required = false) Integer codinv,
            @RequestParam(required = false) String situacion) {
        return service.listarPrestamos(desde, hasta, estudiante, codinv, situacion);
    }

    @GetMapping("/prestamos/{codp}")
    public PrestamoVista obtenerPrestamo(@PathVariable Integer codp) {
        return service.obtenerPrestamo(codp);
    }

    @GetMapping
    public List<DevolucionVista> listar(@RequestParam(required = false) Integer codp) {
        return service.listarDevoluciones(codp);
    }

    @GetMapping("/{codd}")
    public DevolucionVista obtener(@PathVariable Integer codd) {
        return service.obtenerDevolucion(codd);
    }

    @PostMapping
    public ResponseEntity<DevolucionVista> guardar(@RequestBody SolicitudDevolucion solicitud) {
        return ResponseEntity.status(201).body(service.guardar(solicitud));
    }

    // B-14: listado para filtros de anulación de devoluciones
    @GetMapping("/anulaciones")
    public List<AnulacionVista> listarAnulaciones(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String estudiante,
            @RequestParam(defaultValue = "TODOS") String estado) {
        return service.listarAnulaciones(desde, hasta, estudiante, estado);
    }

    @PutMapping("/{codd}/anular")
    public DevolucionVista anular(@PathVariable Integer codd) {
        return service.anular(codd);
    }

}
