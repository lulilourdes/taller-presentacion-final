package com.proyecto.taller1.model.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccesoUpdateDTO {
    // Para modificar solo la contraseña (el login puede venir bloqueado desde frontend)

    @NotBlank(message = "La nueva contraseña es obligatoria.")
    @Size(min = 6, max = 50, message = "La contraseña debe tener al menos 6 caracteres.")
    private String passwd;

    @NotBlank(message = "Debe confirmar la nueva contraseña.")
    private String repetirPasswd;
}