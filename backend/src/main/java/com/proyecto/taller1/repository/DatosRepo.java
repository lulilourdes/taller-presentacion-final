package com.proyecto.taller1.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.proyecto.taller1.model.DatosE;
import com.proyecto.taller1.model.PersonaE;

@Repository
public interface DatosRepo extends JpaRepository<DatosE, Integer> {
    Optional<DatosE> findByPersona(PersonaE persona);
}