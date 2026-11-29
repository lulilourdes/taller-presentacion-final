package com.proyecto.taller1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.proyecto.taller1.model.PersonaE;

@Repository
public interface PersonaRepo extends JpaRepository<PersonaE, Integer> {

    @Query("SELECT COALESCE(MAX(p.codper), 0) + 1 FROM PersonaE p")
    Integer obtenerSiguienteCodper();
}