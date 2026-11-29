package com.proyecto.taller1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class TelefonoId implements Serializable {

    @Column(name = "codper")
    private Integer codper; // Cambiado de Long a Integer

    @Column(name = "numero", length = 20)
    private String numero;
}