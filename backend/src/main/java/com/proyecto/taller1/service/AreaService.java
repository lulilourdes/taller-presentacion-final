package com.proyecto.taller1.service;

import com.proyecto.taller1.model.AreaE;
import com.proyecto.taller1.repository.AreaRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AreaService {

    private final AreaRepo areaRepo;

    public AreaService(AreaRepo areaRepo) {
        this.areaRepo = areaRepo;
    }

    public List<AreaE> listarTodos() {
        return areaRepo.findAll();
    }

    public List<AreaE> listarActivos() {
        return areaRepo.findAll().stream()
                .filter(a -> a.getEstado() != null && a.getEstado() == 1)
                .toList();
    }

    public Optional<AreaE> buscarPorId(Integer coda) {
        return areaRepo.findById(coda);
    }

    public AreaE guardar(AreaE area) {
        if (area.getCoda() == null) {
            Integer nuevoCodigo = areaRepo.findAll().stream()
                    .map(AreaE::getCoda)
                    .max(Integer::compareTo)
                    .orElse(0) + 1;

            area.setCoda(nuevoCodigo);
        }

        area.setEstado(1);
        return areaRepo.save(area);
    }

    public Optional<AreaE> actualizar(Integer coda, AreaE datos) {
        return areaRepo.findById(coda).map(area -> {
            area.setNombre(datos.getNombre());
            return areaRepo.save(area);
        });
    }

    public boolean eliminar(Integer coda) {
        return cambiarEstado(coda, 0);
    }

    public boolean habilitar(Integer coda) {
        return cambiarEstado(coda, 1);
    }

    private boolean cambiarEstado(Integer coda, Integer estado) {
        Optional<AreaE> encontrado = areaRepo.findById(coda);

        if (encontrado.isEmpty()) {
            return false;
        }

        AreaE area = encontrado.get();
        area.setEstado(estado);
        areaRepo.save(area);
        return true;
    }
}
