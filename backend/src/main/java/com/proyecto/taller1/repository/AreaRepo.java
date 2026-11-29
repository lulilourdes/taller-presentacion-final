package com.proyecto.taller1.repository;

import com.proyecto.taller1.model.AreaE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AreaRepo extends JpaRepository<AreaE, Integer> {
}