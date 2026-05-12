package com.tecsup.integratec_backend.dto;
import lombok.Data;
import lombok.AllArgsConstructor;
 
// Es lo que el backend DEVUELVE al frontend cuando el login es exitoso
// El frontend lo usará para:
//   1. Guardar el token en localStorage
//   2. Mostrar el nombre del usuario en pantalla
//   3. Saber el rol para decidir a qué pantalla redirigir
@Data
@AllArgsConstructor
public class LoginResponse {
     private String token;   // El JWT generado (cadena larga tipo "eyJ...")
    private String nombre;  // Para mostrar "Bienvenido, Carlos" en pantalla
    private String rol;     // "ESTUDIANTE" o "ADMIN"
    
}
