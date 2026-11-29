package com.proyecto.taller1.controller;
import com.proyecto.taller1.service.PrestamoService;
import com.proyecto.taller1.service.PrestamoService.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {
 private final PrestamoService service;
 public PrestamoController(PrestamoService service){this.service=service;}
 
 @GetMapping 
 public List<Prestamo> listar(@RequestParam(required=false) LocalDate desde,
@RequestParam(required=false) LocalDate hasta,@RequestParam(required=false) String estudiante,

@RequestParam(required=false) Integer estado)
 {return service.listar(desde,hasta,estudiante,estado);}
 @GetMapping("/estudiantes") public List<Estudiante> estudiantes(){return service.estudiantes();}
 
 @GetMapping("/ejemplares-libres") public List<EjemplarLibre> libres(){return service.libres();}
 
 @GetMapping("/{codp}") public Prestamo obtener(@PathVariable Integer codp){return service.obtener(codp);}
 
 @PostMapping public ResponseEntity<Prestamo> guardar(@RequestBody NuevoPrestamo datos)
 {return ResponseEntity.status(201).body(service.guardar(datos));}
 
 @PutMapping("/{codp}/eliminar") public Prestamo anular(@PathVariable Integer codp)
 {return service.anular(codp);}
 
 @GetMapping("/mis-prestamos/contador")
 public Long contarMisPrestamos() {
     return service.contarMisPrestamos();
 }
}
