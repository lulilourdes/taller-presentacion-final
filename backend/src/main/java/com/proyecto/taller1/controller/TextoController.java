package com.proyecto.taller1.controller;

import com.proyecto.taller1.model.TextoE;
import com.proyecto.taller1.service.TextoService;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/textos")
public class TextoController {
    private final TextoService service;

    public TextoController(TextoService service) {
        this.service = service;
    }

    @GetMapping
    public List<TextoE> listarTodos() {
        return service.listarTodos();
    }

    @GetMapping("/activos")
    public List<TextoE> listarActivos() {
        return service.listarActivos();
    }

    @GetMapping("/bajas")
    public List<TextoE> listarBajas() {
        return service.listarBajas();
    }

    // Estructura JSON estable: content, number, size, totalElements, totalPages.
    // Evita el warning de serializacion directa de PageImpl y mantiene tu Angular.
    @GetMapping("/buscar")
    public Map<String, Object> buscar(
            @RequestParam(defaultValue = "") String busqueda,
            @RequestParam(defaultValue = "0") Integer area,
            @RequestParam(defaultValue = "0") Integer editorial,
            @RequestParam(defaultValue = "0") Integer tipo,
            @RequestParam(defaultValue = "-1") Integer estado,
            @RequestParam(defaultValue = "0") int pagina) {
        Page<TextoE> resultado = service.buscar(busqueda, area, editorial, tipo, estado, pagina);
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("content", resultado.getContent());
        respuesta.put("number", resultado.getNumber());
        respuesta.put("size", resultado.getSize());
        respuesta.put("totalElements", resultado.getTotalElements());
        respuesta.put("totalPages", resultado.getTotalPages());
        return respuesta;
    }

    @GetMapping("/{codt}")
    public ResponseEntity<TextoE> obtener(@PathVariable Integer codt) {
        return service.obtenerPorId(codt).map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TextoE> guardar(@RequestBody TextoE datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.guardar(datos));
    }

    @PutMapping("/{codt}")
    public ResponseEntity<TextoE> actualizar(@PathVariable Integer codt,
                                              @RequestBody TextoE datos) {
        return service.actualizar(codt, datos).map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Alternativa de guardado completo en UNA peticion. En FormData:
    // "datos": JSON como application/json, "archivo": PDF si SW=1.
    @PostMapping(value = "/completo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TextoE> guardarCompleto(
            @RequestPart("datos") TextoE datos,
            @RequestPart(value = "archivo", required = false) MultipartFile archivo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.guardarCompleto(datos, archivo));
    }

    @PutMapping(value = "/{codt}/completo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TextoE> actualizarCompleto(
            @PathVariable Integer codt,
            @RequestPart("datos") TextoE datos,
            @RequestPart(value = "archivo", required = false) MultipartFile archivo) {
        return ResponseEntity.ok(service.actualizarCompleto(codt, datos, archivo));
    }

    @PutMapping("/{codt}/tipo/{codtipo}")
    public ResponseEntity<TextoE> asignarTipo(@PathVariable Integer codt,
                                               @PathVariable Integer codtipo) {
        return ResponseEntity.ok(service.asignarTipo(codt, codtipo));
    }

    @PutMapping("/{codt}/eliminar")
    public ResponseEntity<Void> eliminar(@PathVariable Integer codt) {
        return service.eliminar(codt) ? ResponseEntity.noContent().build()
            : ResponseEntity.notFound().build();
    }

    @PutMapping("/{codt}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer codt) {
        return service.habilitar(codt) ? ResponseEntity.noContent().build()
            : ResponseEntity.notFound().build();
    }

    @PostMapping(value = "/{codt}/documento", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TextoE> subirDocumento(@PathVariable Integer codt,
                                                   @RequestParam("archivo") MultipartFile archivo) {
        return ResponseEntity.ok(service.subirDocumento(codt, archivo));
    }

    @GetMapping("/{codt}/documento")
    public ResponseEntity<Resource> descargarDocumento(@PathVariable Integer codt) {
        Resource archivo = service.descargarDocumento(codt);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=texto-" + codt + ".pdf")
            .body(archivo);
    }
}
