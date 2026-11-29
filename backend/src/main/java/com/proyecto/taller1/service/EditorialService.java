
package com.proyecto.taller1.service;

import com.proyecto.taller1.model.EditorialE;
import com.proyecto.taller1.repository.EditorialRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EditorialService {

    private final EditorialRepo repo;

    public EditorialService(EditorialRepo repo) {
        this.repo = repo;
    }

    public List<EditorialE> listarTodos() {
        return repo.findAll();
    }

    public List<EditorialE> listarActivos() {
        return repo.findAll().stream()
                .filter(e -> e.getEstado() != null && e.getEstado() == 1)
                .toList();
    }

    public Optional<EditorialE> buscarPorId(Integer code) {
        return repo.findById(code);
    }

    public EditorialE guardar(EditorialE editorial) {
        Integer codigo = repo.findAll().stream()
                .map(EditorialE::getCode)
                .max(Integer::compareTo)
                .orElse(0) + 1;

        editorial.setCode(codigo);
        editorial.setEstado(1);
        return repo.save(editorial);
    }

    public Optional<EditorialE> actualizar(Integer code, EditorialE datos) {
        return repo.findById(code).map(editorial -> {
            editorial.setNombre(datos.getNombre());
            return repo.save(editorial);
        });
    }

    public boolean eliminar(Integer code) {
        return cambiarEstado(code, 0);
    }

    public boolean habilitar(Integer code) {
        return cambiarEstado(code, 1);
    }

    private boolean cambiarEstado(Integer code, Integer estado) {
        Optional<EditorialE> encontrado = repo.findById(code);

        if (encontrado.isEmpty()) {
            return false;
        }

        EditorialE editorial = encontrado.get();
        editorial.setEstado(estado);
        repo.save(editorial);
        return true;
    }
}
