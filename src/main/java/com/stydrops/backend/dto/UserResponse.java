package com.stydrops.backend.dto;

import com.stydrops.backend.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    
    private Long id;
    private String nombre;
    private String correo;
    private User.Role rol;
    private Integer largoContraseña;
    
    // No incluimos la contraseña en la respuesta por seguridad
    // Solo incluimos el largo de la contraseña para información
}

