package com.proyecto.taller1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.proyecto.taller1.model.ProcesoE;

@Repository
public interface ProcesoRepo extends JpaRepository<ProcesoE, Integer> {

}