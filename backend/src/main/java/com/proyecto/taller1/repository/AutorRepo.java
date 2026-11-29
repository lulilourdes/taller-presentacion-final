
package com.proyecto.taller1.repository;

import com.proyecto.taller1.model.AutorE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AutorRepo extends JpaRepository<AutorE, Integer> {
}
