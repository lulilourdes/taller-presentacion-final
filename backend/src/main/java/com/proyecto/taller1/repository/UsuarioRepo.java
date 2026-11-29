package com.proyecto.taller1.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.proyecto.taller1.model.UsuarioE;

@Repository
public interface UsuarioRepo extends JpaRepository<UsuarioE, String> {
    
    Optional<UsuarioE> findByLogin(String login);
    
    boolean existsByLogin(String login);
    
    boolean existsByPersonaCodper(Integer codper);
}