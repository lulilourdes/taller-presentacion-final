package com.proyecto.taller1.repository;
import com.proyecto.taller1.model.MprestamoE;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
public interface MprestamoRepo extends JpaRepository<MprestamoE,Integer> {
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select p from MprestamoE p where p.codp=:codp")
 Optional<MprestamoE> bloquear(@Param("codp") Integer codp);
}
