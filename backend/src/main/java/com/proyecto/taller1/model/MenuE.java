package com.proyecto.taller1.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Entity
@Table(name = "menus")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class MenuE {

    @Id
    @Column(name = "codm", nullable = false)
    private Integer codm;

    @Column(name = "nombre", nullable = false, length = 40)
    private String nombre;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    // Mantenemos la relacion inversa de Roles.menus por ROLME.
    @ManyToMany(mappedBy = "menus")
    @JsonIgnore
    private Set<Roles> roles;

    // Solo se utiliza en las respuestas del menu dinamico; NO es columna de MENUS.
    @Transient
    private List<Map<String, Object>> procesos;
}
