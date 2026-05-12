package com.tecsup.integratec_backend.dto;
import lombok.Data;
// Es una clase simple que SOLO sirve para recibir los datos del formulario de registro
// NO tiene anotaciones de base de datos porque NUNCA se guarda directamente en la BD
// Separar esto del modelo Usuario.java es importante porque:
//   - El formulario solo envía nombre, correo y contraseña
//   - Pero Usuario.java también tiene campos como activo, fechaCreacion, rol
//   - Si usaras Usuario.java directamente, el usuario podría enviar esos campos y manipularlos
@Data
public class RegistroRequest {
     // El nombre completo del estudiante
    private String nombre;
 
    // El código único del estudiante (ej: "2023001")
    private String codigoEstudiante;
 
    // El correo institucional — el Service validará que termine en @tecsup.edu.pe
    private String correo;
 
    // La contraseña en texto plano — el Service la encriptará con BCrypt
    // antes de guardarla. Aquí llega como el usuario la escribió
    private String password;
   
}
