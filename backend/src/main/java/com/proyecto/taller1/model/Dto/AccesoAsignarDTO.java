package com.proyecto.taller1.model.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccesoAsignarDTO {
    // B-4.5: ASIGNAR DATOS DE ACCESO

    @NotNull(message = "Debe seleccionar una persona para asignar acceso.")
    private Integer codper;

    @NotBlank(message = "El nombre de usuario es obligatorio.")
    @Size(min = 4, max = 20, message = "El usuario debe tener entre 4 y 20 caracteres.")
    private String login;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Size(min = 6, max = 50, message = "La contraseña debe tener al menos 6 caracteres.")
    private String passwd;

    @NotBlank(message = "Debe confirmar la contraseña.")
    private String repetirPasswd;
}