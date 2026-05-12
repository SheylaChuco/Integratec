package com.tecsup.integratec_backend.dto;
import lombok.Data;
 
// Recibe los datos del formulario de login
// Solo necesita correo y contraseña — nada más
@Data
public class LoginRequest {
    private String correo;
    private String password;
}
