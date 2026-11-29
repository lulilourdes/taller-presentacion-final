package com.proyecto.taller1.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "mdevol")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class DevolucionE {
    @Id
    @Column(name = "codd")
    private Integer codd;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @Column(name = "login", nullable = false, length = 15)
    private String login;

    @Column(name = "codp", nullable = false)
    private Integer codp;
}
