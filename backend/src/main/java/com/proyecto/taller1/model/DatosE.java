package com.proyecto.taller1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "datos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DatosE {

    @Id
    @Column(name = "ci", nullable = false)
    private Integer ci;

    @OneToOne
    @JoinColumn(name = "codper", nullable = false)
    private PersonaE persona;
    
    
}