
package com.proyecto.taller1.controller;

import com.proyecto.taller1.model.EditorialE;
import com.proyecto.taller1.service.EditorialService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/editoriales")
public class EditorialController {

	private final EditorialService service;

	public EditorialController(EditorialService service) {
		this.service = service;
	}

	@GetMapping
	public List<EditorialE> listarTodos() {
		return service.listarTodos();
	}

	@GetMapping("/activos")
	public List<EditorialE> listarActivos() {
		return service.listarActivos();
	}

	@GetMapping("/{code}")
	public ResponseEntity<EditorialE> buscarPorId(@PathVariable Integer code) {

		return service.buscarPorId(code).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<EditorialE> guardar(@RequestBody EditorialE editorial) {

		if (!nombreValido(editorial.getNombre())) {
			return ResponseEntity.badRequest().build();
		}

		return ResponseEntity.status(201).body(service.guardar(editorial));
	}

	@PutMapping("/{code}")
	public ResponseEntity<EditorialE> actualizar(@PathVariable Integer code, @RequestBody EditorialE datos) {

		if (!nombreValido(datos.getNombre())) {
			return ResponseEntity.badRequest().build();
		}

		return service.actualizar(code, datos).map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PutMapping("/{code}/eliminar")
	public ResponseEntity<Void> eliminar(@PathVariable Integer code) {

		return service.eliminar(code) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
	}

	@PutMapping("/{code}/habilitar")
	public ResponseEntity<Void> habilitar(@PathVariable Integer code) {

		return service.habilitar(code) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
	}

	private boolean nombreValido(String nombre) {
		return nombre != null && !nombre.isBlank() && nombre.length() <= 40;
	}
}
