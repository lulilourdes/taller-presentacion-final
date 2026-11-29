package com.proyecto.taller1.repository;

import com.proyecto.taller1.model.MprestamoE;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PrestamoRepo extends JpaRepository<MprestamoE, Integer> {

    // Necesario para impedir modificaciones simultáneas del mismo préstamo
    // y compatible con la Gestión de Devoluciones B-13.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM MprestamoE p WHERE p.codp = :codp")
    Optional<MprestamoE> bloquear(@Param("codp") Integer codp);
}
