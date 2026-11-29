package com.proyecto.taller1.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
@Entity @Table(name="mprestamo")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class MprestamoE {
 @Id @Column(name="codp") private Integer codp;
 @Column(name="fecha",nullable=false) private LocalDate fecha;
 @Column(name="fini",nullable=false) private LocalDate fini;
 @Column(name="ffin",nullable=false) private LocalDate ffin;
 @Column(name="tipopres",nullable=false) private Integer tipopres;
 @Column(name="estado",nullable=false) private Integer estado;
 @Column(name="ci",nullable=false) private Integer ci;
 @Column(name="login",nullable=false,length=15) private String login;
}
