package com.proyecto.taller1.controller;

import com.proyecto.taller1.service.CatalogoService;
import com.proyecto.taller1.service.CatalogoService.TextoDigitalVista;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * B-20 y B-20.1. Catalogo publico de ejemplares digitales.
 * Estas rutas no requieren JWT porque el catalogo es la pantalla de inicio.
 */
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/catalogo")
public class CatalogoController {

    private final CatalogoService service;

    public CatalogoController(CatalogoService service) {
        this.service = service;
    }

    // GET /api/catalogo/buscar?busqueda=&area=0&editorial=0&tipo=0&autor=0&pagina=0
    // Todos los filtros son opcionales; 0 significa "todos".
    @GetMapping("/buscar")
    public Map<String, Object> buscar(@RequestParam(defaultValue = "") String busqueda,
                                      @RequestParam(defaultValue = "0") Integer area,
                                      @RequestParam(defaultValue = "0") Integer editorial,
                                      @RequestParam(defaultValue = "0") Integer tipo,
                                      @RequestParam(defaultValue = "0") Integer autor,
                                      @RequestParam(defaultValue = "0") int pagina) {
        return service.buscar(busqueda, area, editorial, tipo, autor, pagina);
    }

    @GetMapping("/filtros")
    public Map<String, Object> filtros() {
        return service.filtros();
    }

    @GetMapping("/{codt}")
    public TextoDigitalVista obtener(@PathVariable Integer codt) {
        return service.obtener(codt);
    }

    // B-20.1. Visualizar el ejemplar seleccionado en el navegador.
    @GetMapping("/{codt}/documento")
    public ResponseEntity<Resource> verDocumento(@PathVariable Integer codt) {
        Resource archivo = service.descargar(codt);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=texto-" + codt + ".pdf")
                .body(archivo);
    }
}
