package com.proyecto.taller1.repository;

import com.proyecto.taller1.model.EjemplarE;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EjemplarRepo extends JpaRepository<EjemplarE, Integer> {
    List<EjemplarE> findByTextoCodt(Integer codt);

    // Evita que dos prestamos tomen simultaneamente el mismo ejemplar (B-12/B-13).
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM EjemplarE e WHERE e.codinv = :codinv")
    Optional<EjemplarE> bloquear(@Param("codinv") Integer codinv);
}