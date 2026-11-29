package com.proyecto.taller1.repository;

import com.proyecto.taller1.model.TextoE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TextoRepo extends JpaRepository<TextoE, Integer> {
    List<TextoE> findAllByOrderByCodtDesc();
}
