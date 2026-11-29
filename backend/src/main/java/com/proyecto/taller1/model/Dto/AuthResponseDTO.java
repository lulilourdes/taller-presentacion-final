
package com.proyecto.taller1.model.Dto;

import com.proyecto.taller1.model.Roles;
import lombok.*;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDTO {

    private String login;
    private String message;
    private String token;
    private Boolean status;
    private String usuario;
    private String fecha;
    private List<Roles> roles;

    // NUEVO: cantidad de préstamos del usuario
    private Long cantidadPrestamos;
}