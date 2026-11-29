package com.proyecto.taller1.service;

import com.proyecto.taller1.model.PersonaE;
import com.proyecto.taller1.model.Telefono;
import com.proyecto.taller1.model.TelefonoId;
import com.proyecto.taller1.repository.PersonaRepo;
import com.proyecto.taller1.repository.TelefonoRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TelefonoService {

    private final TelefonoRepo telefonoRepository;
    private final PersonaRepo personaRepository;

    @Transactional(readOnly = true)
    public List<Telefono> listarPorPersona(Integer codper) {
        // Asegúrate de que este método existe en TelefonoRepo o usa findByPersona(persona)
        return telefonoRepository.findByPersona_Codper(codper);
    }

    @Transactional
    public Telefono guardar(Integer codper, String numero) {
        PersonaE persona = personaRepository.findById(codper)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada con código: " + codper));

        // 1. Crear la clave primaria compuesta
        TelefonoId id = new TelefonoId(codper, numero);

        // 2. Crear el objeto Telefono y asignar sus propiedades
        Telefono telefono = new Telefono();
        telefono.setId(id);
        telefono.setPersona(persona);

        return telefonoRepository.save(telefono);
    }

    @Transactional
    public void eliminar(Integer codper, String numero) {
        // Crear la ID compuesta
        TelefonoId id = new TelefonoId(codper, numero);
        telefonoRepository.deleteById(id);
    }
}