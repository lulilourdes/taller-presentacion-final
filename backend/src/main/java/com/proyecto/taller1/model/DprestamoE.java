package com.proyecto.taller1.model;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="dprestamo") @IdClass(DprestamoId.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DprestamoE {
 @Id @Column(name="codp") private Integer codp;
 @Id @Column(name="codinv") private Integer codinv;
 @Column(name="estado",nullable=false) private Integer estado;
}
