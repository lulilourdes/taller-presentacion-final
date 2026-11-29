package com.proyecto.taller1.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "personas")
public class PersonaE {

    @Id
    @Column(name = "codper", nullable = false)
    private Integer codper; // Sin @GeneratedValue

    @Column(name = "nombre", length = 60)
    private String nombre;

    @Column(name = "ap", length = 40)
    private String ap;

    @Column(name = "am", length = 40)
    private String am;

    @Column(name = "genero", length = 1)
    private String genero;

    @Column(name = "estado")
    private Integer estado;

    @Column(name = "tipoper", length = 1)
    private String tipoper;

    @Column(name = "foto", length = 255)
    private String foto;

   
    @OneToOne(mappedBy = "persona", cascade = CascadeType.ALL)
    @JsonIgnore
    private DatosE datos;
    
}