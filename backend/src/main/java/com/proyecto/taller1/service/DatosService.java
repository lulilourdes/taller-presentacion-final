package com.proyecto.taller1.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.proyecto.taller1.model.DatosE;
import com.proyecto.taller1.repository.DatosRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DatosService {

    private final DatosRepo datosRepo;

    public List<DatosE> listar() {
        return datosRepo.findAll();
    }

    public Optional<DatosE> buscarPorId(Integer ci) {
        return datosRepo.findById(ci);
    }

    public DatosE guardar(DatosE datos) {
        return datosRepo.save(datos);
    }

    public DatosE actualizar(Integer ci, DatosE datos) {

        DatosE existente = datosRepo.findById(ci)
                .orElseThrow(() -> new RuntimeException("Datos no encontrados"));

        existente.setPersona(datos.getPersona());

        return datosRepo.save(existente);
    }

    public void eliminar(Integer ci) {

        if (!datosRepo.existsById(ci)) {
            throw new RuntimeException("Datos no encontrados");
        }

        datosRepo.deleteById(ci);
    }
}