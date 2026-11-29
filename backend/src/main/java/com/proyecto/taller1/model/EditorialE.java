
package com.proyecto.taller1.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "editoriales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EditorialE {

    @Id
    @Column(name = "code")
    private Integer code;

    @Column(name = "nombre", nullable = false, length = 40)
    private String nombre;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}
