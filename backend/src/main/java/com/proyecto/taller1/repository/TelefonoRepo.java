package com.proyecto.taller1.repository;

import com.proyecto.taller1.model.PersonaE;
import com.proyecto.taller1.model.Telefono;
import com.proyecto.taller1.model.TelefonoId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TelefonoRepo extends JpaRepository<Telefono, TelefonoId> {
    
    // Método para buscar teléfonos por el objeto Persona
    List<Telefono> findByPersona(PersonaE persona);

    // Método para buscar teléfonos directamente por el código de la persona (codper)
    List<Telefono> findByPersona_Codper(Integer codper);
}