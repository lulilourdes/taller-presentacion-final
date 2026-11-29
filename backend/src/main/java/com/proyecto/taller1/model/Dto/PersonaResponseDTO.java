package com.proyecto.taller1.model.Dto;

import lombok.Data;
import java.util.List;

import jakarta.transaction.Transactional;

@Data
@Transactional
public class PersonaResponseDTO {
    private Integer codper;
    private Integer ci;
    private String nombre;
    private String ap;
    private String am;
    private String genero;
    private Integer estado;    // 1 = Activo, 0 = Bajas
    private String tipoper;
    private String foto;
    private Boolean tieneUsuario; // Para la columna 'K' (Si tiene login/password)
    private String login;
    private List<String> telefonos;
}