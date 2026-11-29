package com.proyecto.taller1.model.Dto;


import lombok.Data;
import java.util.List;

@Data
public class PersonaCreateDTO {
    // Tabla DATOS
    private Integer ci;

    // Tabla PERSONAS
    private String nombre;
    private String ap;
    private String am;
    private String genero;    // "M" o "F"
    private String tipoper;   // "A" (Administrativo) o "P" (Público)
    private String foto;

    // Tabla TELEFONOS (Múltiples números)
    private List<String> telefonos;
}