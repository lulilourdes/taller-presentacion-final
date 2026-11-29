
package com.proyecto.taller1.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "autores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AutorE {

    @Id
    @Column(name = "coda")
    private Integer coda;

    @Column(name = "nombre", nullable = false, length = 60)
    private String nombre;

    @Column(name = "ap", length = 40, nullable = false)
    private String ap;

    @Column(name = "am", length = 40)
    private String am;

    @Column(name = "genero", length = 1)
    private String genero;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}
