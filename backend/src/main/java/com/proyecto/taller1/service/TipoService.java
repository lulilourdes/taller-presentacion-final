
package com.proyecto.taller1.service;

import com.proyecto.taller1.model.TipoE;
import com.proyecto.taller1.repository.TipoRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TipoService {

	private final TipoRepo repo;

	public TipoService(TipoRepo repo) {
		this.repo = repo;
	}

	public List<TipoE> listarTodos() {
		return repo.findAll();
	}

	public List<TipoE> listarActivos() {
		return repo.findAll().stream().filter(t -> t.getEstado() != null && t.getEstado() == 1).toList();
	}

	public Optional<TipoE> buscarPorId(Integer codtipo) {
		return repo.findById(codtipo);
	}

	public TipoE guardar(TipoE tipo) {
		Integer codigo = repo.findAll().stream().map(TipoE::getCodtipo).max(Integer::compareTo).orElse(0) + 1;

		tipo.setCodtipo(codigo);
		tipo.setEstado(1);

		return repo.save(tipo);
	}

	public Optional<TipoE> actualizar(Integer codtipo, TipoE datos) {
		return repo.findById(codtipo).map(tipo -> {
			tipo.setNombre(datos.getNombre());
			tipo.setSw(datos.getSw());
			return repo.save(tipo);
		});
	}

	public boolean eliminar(Integer codtipo) {
		return cambiarEstado(codtipo, 0);
	}

	public boolean habilitar(Integer codtipo) {
		return cambiarEstado(codtipo, 1);
	}

	private boolean cambiarEstado(Integer codtipo, Integer estado) {
		Optional<TipoE> encontrado = repo.findById(codtipo);

		if (encontrado.isEmpty()) {
			return false;
		}

		TipoE tipo = encontrado.get();
		tipo.setEstado(estado);
		repo.save(tipo);
		return true;
	}
}
