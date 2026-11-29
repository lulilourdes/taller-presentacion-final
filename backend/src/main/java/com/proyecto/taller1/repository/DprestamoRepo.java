package com.proyecto.taller1.repository;
import com.proyecto.taller1.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DprestamoRepo extends JpaRepository<DprestamoE,DprestamoId> {
 List<DprestamoE> findByCodpOrderByCodinv(Integer codp);
}
