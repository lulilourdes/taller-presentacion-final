package com.proyecto.taller1.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "areas")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class AreaE {

    @Id
    @Column(name = "coda")
    private Integer coda;

    @Column(name = "nombre", nullable = false, length = 40)
    private String nombre;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}