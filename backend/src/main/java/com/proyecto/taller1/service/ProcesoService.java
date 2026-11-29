package com.proyecto.taller1.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.proyecto.taller1.model.ProcesoE;
import com.proyecto.taller1.repository.ProcesoRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProcesoService {

    private final ProcesoRepo procesoRepo;

    public List<ProcesoE> listar() {
        return procesoRepo.findAll();
    }

    public Optional<ProcesoE> buscarPorId(Integer codp) {
        return procesoRepo.findById(codp);
    }

    public ProcesoE guardar(ProcesoE proceso) {
        return procesoRepo.save(proceso);
    }

    public ProcesoE actualizar(
            Integer codp,
            ProcesoE proceso) {

        ProcesoE existente = procesoRepo.findById(codp)
                .orElseThrow(() ->
                    new RuntimeException("Proceso no encontrado")
                );

        existente.setNombre(proceso.getNombre());
        existente.setEnlace(proceso.getEnlace());
        existente.setEstado(proceso.getEstado());

        return procesoRepo.save(existente);
    }

    public void eliminar(Integer codp) {

        if (!procesoRepo.existsById(codp)) {
            throw new RuntimeException("Proceso no encontrado");
        }

        procesoRepo.deleteById(codp);
    }
}