package com.proyecto.taller1.repository;

import com.proyecto.taller1.model.DevolucionE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DevolucionRepo extends JpaRepository<DevolucionE, Integer> {
    List<DevolucionE> findByCodpOrderByCoddDesc(Integer codp);
}
