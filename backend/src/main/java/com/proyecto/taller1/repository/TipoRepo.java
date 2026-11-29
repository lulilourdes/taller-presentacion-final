
package com.proyecto.taller1.repository;

import com.proyecto.taller1.model.TipoE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TipoRepo extends JpaRepository<TipoE, Integer> {
}
