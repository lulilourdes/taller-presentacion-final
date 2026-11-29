package com.proyecto.taller1.repository;

import com.proyecto.taller1.model.Roles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RolesRepo extends JpaRepository<Roles, Long> {

    Optional<Roles> findByNombre(String nombre);
    List<Roles> findByEstado(Integer estado);

    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndCodrNot(String nombre, Long codr);

    @Query("SELECT COALESCE(MAX(r.codr), 0) FROM Roles r")
    Long ultimoCodigo();
}