package com.proyecto.taller1.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ejemplares")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EjemplarE {

    @Id
    @Column(name = "codinv")
    private Integer codinv;

    @Column(name = "disponible", nullable = false)
    private Integer disponible;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "codt", nullable = false)
    private TextoE texto;

    @Column(name = "per_resp", nullable = false)
    private Integer perResp;

    @Column(name = "per_anula")
    private Integer perAnula;
}