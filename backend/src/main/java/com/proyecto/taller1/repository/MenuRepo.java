package com.proyecto.taller1.repository;

import com.proyecto.taller1.model.MenuE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface MenuRepo extends JpaRepository<MenuE, Integer> {
    @Query("select max(m.codm) from MenuE m")
    Integer obtenerUltimoCodigo();

    Optional<MenuE> findByNombreIgnoreCase(String nombre);
}
