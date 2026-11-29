package com.proyecto.taller1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "procesos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProcesoE {

    @Id
    @Column(name = "codp", nullable = false)
    private Integer codp;

    @Column(name = "nombre", nullable = false, length = 40)
    private String nombre;

    @Column(name = "enlace", nullable = false, length = 60)
    private String enlace;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    // La relacion MENUS N:M PROCESOS se administra con la tabla MEPRO
    // desde ProcesoMenuService (B-17), sin mapeo JPA de la tabla intermedia.
}