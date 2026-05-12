package com.tecsup.integratec_backend.controller;
import com.tecsup.integratec_backend.dto.LoginRequest;
import com.tecsup.integratec_backend.dto.LoginResponse;
import com.tecsup.integratec_backend.dto.RegistroRequest;
import com.tecsup.integratec_backend.model.Usuario;
import com.tecsup.integratec_backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
 
import java.util.Map;
 
// @RestController combina dos anotaciones:
//   @Controller → marca la clase como controlador de Spring MVC
//   @ResponseBody → indica que los métodos devuelven JSON directamente (no vistas HTML)
@RestController
 
// @RequestMapping define el prefijo de URL para todos los endpoints de esta clase
// Todos los métodos empezarán con /api/auth/
@RequestMapping("/api/auth")
 
// Permite peticiones desde cualquier origen durante el desarrollo
// En producción cambiar por el dominio específico del frontend
@CrossOrigin(origins = "*")
 
@RequiredArgsConstructor
public class AuthController {
    // El Controller SOLO llama al Service — nunca accede al Repository directamente
    // Esto mantiene las capas separadas (Controller → Service → Repository → BD)
    private final AuthService authService;
 
    // ─── ENDPOINT 1: POST /api/auth/registro ─────────────────────────────────
    // @PostMapping indica que este método responde a peticiones HTTP POST
    // @RequestBody convierte el JSON del body de la petición en el objeto RegistroRequest
    // ResponseEntity<?> permite controlar el código HTTP de respuesta (201, 400, 500)
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody RegistroRequest request) {
        try {
            // Llamamos al Service para ejecutar la lógica de registro
            Usuario usuario = authService.registrar(request);
 
            // Si llegamos aquí, el registro fue exitoso
            // Devolvemos 201 CREATED con los datos del usuario (sin el passwordHash)
            // Map.of() crea una respuesta JSON simple con los campos que queremos mostrar
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "mensaje", "Registro exitoso",
                "id", usuario.getId(),
                "nombre", usuario.getNombre(),
                "correo", usuario.getCorreo(),
                "rol", usuario.getRol().name()
                // Nota: NO incluimos passwordHash en la respuesta por seguridad
            ));
 
        } catch (RuntimeException e) {
            // Si el Service lanzó una excepción (correo duplicado, código duplicado, etc.)
            // devolvemos 400 BAD REQUEST con el mensaje de error
            // El frontend mostrará este mensaje debajo del campo correspondiente
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "error", e.getMessage()
            ));
        }
    }
 
    // ─── ENDPOINT 2: POST /api/auth/login ────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // El Service verifica las credenciales y genera el token
            LoginResponse response = authService.login(request);
 
            // 200 OK con el token y los datos del usuario
            // El frontend guardará el token en localStorage para futuras peticiones
            return ResponseEntity.ok(response);
 
        } catch (RuntimeException e) {
            // Credenciales incorrectas → 401 UNAUTHORIZED
            // Nota: el mensaje es genérico "Correo o contraseña incorrectos"
            // para no revelar si el correo existe o no en el sistema
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "error", e.getMessage()
            ));
        }
    }
    
}
