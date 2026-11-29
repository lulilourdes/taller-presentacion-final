package com.proyecto.taller1.service;

import com.proyecto.taller1.model.AutorE;
import com.proyecto.taller1.repository.AutorRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AutorService {

    private final AutorRepo repo;

    public AutorService(AutorRepo repo) {
        this.repo = repo;
    }

    public List<AutorE> listarTodos() {
        return repo.findAll();
    }

    public List<AutorE> listarActivos() {
        return repo.findAll().stream()
                .filter(a -> a.getEstado() != null && a.getEstado() == 1)
                .toList();
    }

    public Optional<AutorE> buscarPorId(Integer coda) {
        return repo.findById(coda);
    }

    public AutorE guardar(AutorE autor) {
        
        boolean apVacio = autor.getAp() == null || autor.getAp().trim().isEmpty();
        boolean amVacio = autor.getAm() == null || autor.getAm().trim().isEmpty();

        if (apVacio && amVacio) {
            throw new IllegalArgumentException("Debe ingresar al menos un apellido (Paterno o Materno).");
        }

        Integer codigo = repo.findAll().stream()
                .map(AutorE::getCoda)
                .max(Integer::compareTo)
                .orElse(0) + 1;

        autor.setCoda(codigo);
        autor.setEstado(1);

        return repo.save(autor);
    }

    public Optional<AutorE> actualizar(Integer coda, AutorE datos) {
    
        return repo.findById(coda).map(autor -> {
            autor.setNombre(datos.getNombre());
            autor.setAp(datos.getAp());
            autor.setAm(datos.getAm());
            autor.setGenero(datos.getGenero());
            return repo.save(autor);
        });
    }

    public boolean eliminar(Integer coda) {
        return cambiarEstado(coda, 0);
    }

    public boolean habilitar(Integer coda) {
        return cambiarEstado(coda, 1);
    }

    private boolean cambiarEstado(Integer coda, Integer estado) {
        Optional<AutorE> encontrado = repo.findById(coda);

        if (encontrado.isEmpty()) {
            return false;
        }

        AutorE autor = encontrado.get();
        autor.setEstado(estado);
        repo.save(autor);
        return true;
    }
}