package com.stydrops.backend.dto;

import com.stydrops.backend.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    
    private Long id;
    private String nombre;
    private String correo;
    private User.Role rol;
    private String token;
}

