package com.proyecto.taller1.controller;

import com.proyecto.taller1.model.EjemplarE;
import com.proyecto.taller1.service.EjemplarService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ejemplares")
public class EjemplarController {

    private final EjemplarService service;

    public EjemplarController(EjemplarService service) {
        this.service = service;
    }

    // GET /api/ejemplares?codt=5&estado=1
    // estado: 1 activos, 0 bajas, sin parametro todos.
    @GetMapping
    public List<EjemplarE> listar(@RequestParam Integer codt,
                                  @RequestParam(required = false) Integer estado) {
        return service.listar(codt, estado);
    }

    @GetMapping("/{codinv}")
    public EjemplarE obtener(@PathVariable Integer codinv) {
        return service.obtener(codinv);
    }

    // POST /api/ejemplares?codt=5
    // JSON: {"codinv":101,"perResp":1} (codigo real de usuario)
    @PostMapping
    public ResponseEntity<EjemplarE> guardar(@RequestParam Integer codt,
                                              @RequestBody EjemplarE datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.guardar(codt, datos));
    }

    // PUT /api/ejemplares/101?nuevo=105
    @PutMapping("/{codinv}")
    public EjemplarE actualizar(@PathVariable Integer codinv,
                                 @RequestParam Integer nuevo) {
        return service.actualizarInventario(codinv, nuevo);
    }

    // PUT /api/ejemplares/101/eliminar?perAnula=1
    @PutMapping("/{codinv}/eliminar")
    public EjemplarE eliminar(@PathVariable Integer codinv,
                               @RequestParam Integer perAnula) {
        return service.eliminar(codinv, perAnula);
    }

    // PUT /api/ejemplares/101/habilitar
    @PutMapping("/{codinv}/habilitar")
    public EjemplarE habilitar(@PathVariable Integer codinv) {
        return service.habilitar(codinv);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> integridad(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "message", "La operacion infringe una relacion de base de datos. Verifique el usuario responsable o si el ejemplar tiene prestamos/devoluciones asociados."
        ));
    }
}
