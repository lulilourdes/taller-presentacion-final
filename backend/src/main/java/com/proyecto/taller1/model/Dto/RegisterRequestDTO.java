package com.proyecto.taller1.model.Dto;

import com.proyecto.taller1.enumeration.RolE;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
//import com.tuempresa.tuproyecto.entity.RolE;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequestDTO {

    @NotBlank(message = "El nombre de usuario es obligatorio.")
    @Size(max = 15, message = "El nombre de usuario no puede superar los 15 caracteres.")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria.")
    private String password;

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Size(max = 60, message = "El nombre completo no puede superar los 60 caracteres.")
    private String nombreCompleto;

    private RolE rol; 
}
