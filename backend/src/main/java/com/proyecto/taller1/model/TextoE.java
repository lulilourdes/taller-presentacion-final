package com.proyecto.taller1.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "textos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TextoE {
    @Id
    @Column(name = "codt")
    private Integer codt;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "resumen", length = 1000)
    private String resumen;

    @Column(name = "isbn", length = 20)
    private String isbn;

    @Column(name = "edicion")
    private Integer edicion;

    @Column(name = "fechapub")
    private LocalDate fechapub;

    // El unico atributo agregado a TEXTOS respecto al PDF.
    @Column(name = "estado", nullable = false)
    private Integer estado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "coda", nullable = false)
    private AreaE area;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "code", nullable = false)
    private EditorialE editorial;

    // No son columnas de TEXTOS: las relaciones estan en TIPOTEX y ESCRIBEN.
    @Transient private TipoE tipo;
    @Transient private Integer codtipo;
    @Transient private String docum;
    @Transient private List<Integer> autoresCodigos;
}
