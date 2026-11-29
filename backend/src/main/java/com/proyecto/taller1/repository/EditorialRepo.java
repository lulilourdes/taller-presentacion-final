
package com.proyecto.taller1.repository;

import com.proyecto.taller1.model.EditorialE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EditorialRepo extends JpaRepository<EditorialE, Integer> {
}
