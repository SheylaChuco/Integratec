package com.tecsup.integratec_backend.service;
import com.tecsup.integratec_backend.dto.LoginRequest;
import com.tecsup.integratec_backend.dto.LoginResponse;
import com.tecsup.integratec_backend.dto.RegistroRequest;
import com.tecsup.integratec_backend.model.Usuario;
import com.tecsup.integratec_backend.repository.UsuarioRepository;
import com.tecsup.integratec_backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
 
// @Service marca esta clase como la capa de "lógica de negocio"
// Spring Boot la detecta automáticamente y la registra como componente
// Es el intermediario entre el Controller (recibe peticiones) y el Repository (accede a la BD)
@Service
 
// @RequiredArgsConstructor es de Lombok — genera automáticamente el constructor
// con todos los campos "final". Esto es la forma moderna de hacer inyección de dependencias
// (en lugar de usar @Autowired en cada campo)
@RequiredArgsConstructor
public class AuthService {
     // Spring Boot inyecta automáticamente estos componentes
    // porque están anotados como @Repository, @Component y @Bean respectivamente
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;  // el BCrypt que definimos en SecurityConfig
    private final JwtUtil jwtUtil;
 
    // ─── MÉTODO 1: Registrar un estudiante nuevo ──────────────────────────────
    // Recibe el DTO con los datos del formulario
    // Devuelve el Usuario ya guardado en la BD (sin el passwordHash por seguridad)
    // Lanza RuntimeException si el correo o código ya existen
    public Usuario registrar(RegistroRequest request) {
 
        // VALIDACIÓN 1: ¿Ya existe ese correo en la BD?
        // Si existe, lanzamos una excepción — el Controller la capturará
        // y devolverá un error 400 al frontend
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new RuntimeException("El correo ya está registrado");
        }
 
        // VALIDACIÓN 2: ¿Ya existe ese código de estudiante?
        if (usuarioRepository.existsByCodigoEstudiante(request.getCodigoEstudiante())) {
            throw new RuntimeException("El código de estudiante ya está en uso");
        }
 
        // VALIDACIÓN 3: ¿El correo es del dominio institucional?
        if (!request.getCorreo().endsWith("@tecsup.edu.pe")) {
            throw new RuntimeException("El correo debe ser @tecsup.edu.pe");
        }
 
        // CONSTRUCCIÓN DEL OBJETO USUARIO
        // Creamos el objeto con los datos validados
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setCodigoEstudiante(request.getCodigoEstudiante());
        usuario.setCorreo(request.getCorreo());
 
        // ENCRIPTACIÓN DE CONTRASEÑA
        // passwordEncoder.encode() aplica BCrypt a la contraseña original
        // "MiClave123" → "$2a$10$..." (hash de 60 caracteres)
        // Este hash es lo que se guarda en la BD — nunca la contraseña original
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
 
        // El rol y activo ya tienen valores por defecto en el modelo
        // (ESTUDIANTE y true respectivamente) — no hay que setearlos
 
        // GUARDAR EN LA BD
        // save() ejecuta un INSERT y devuelve el objeto con el ID generado
        // JPA también llamará al @PrePersist para asignar la fechaCreacion
        return usuarioRepository.save(usuario);
    }
 
    // ─── MÉTODO 2: Login ──────────────────────────────────────────────────────
    // Verifica las credenciales y si son correctas devuelve un LoginResponse con el token
    // Lanza RuntimeException con mensaje genérico si algo falla
    // (No decimos "el correo no existe" porque daría info a atacantes)
    public LoginResponse login(LoginRequest request) {
 
        // PASO 1: Buscar el usuario por correo
        // findByCorreo devuelve Optional — puede estar vacío si el correo no existe
        // orElseThrow lanza la excepción si está vacío (en lugar de devolver null)
        Usuario usuario = usuarioRepository.findByCorreo(request.getCorreo())
            .orElseThrow(() -> new RuntimeException("Correo o contraseña incorrectos"));
 
        // PASO 2: Verificar que la cuenta esté activa
        if (!usuario.getActivo()) {
            throw new RuntimeException("Cuenta deshabilitada. Contacte al administrador");
        }
 
        // PASO 3: Verificar la contraseña
        // passwordEncoder.matches() compara la contraseña ingresada (texto plano)
        // con el hash guardado en la BD
        // BCrypt internamente hashea "MiClave123" y compara con el hash — si coinciden, devuelve true
        // NUNCA comparamos texto plano con texto plano
        if (!passwordEncoder.matches(request.getPassword(), usuario.getPasswordHash())) {
            throw new RuntimeException("Correo o contraseña incorrectos");
        }
 
        // PASO 4: Generar el token JWT
        // Le pasamos el correo (identificador único) y el rol (para autorización)
        // El token se genera con expiración de 8 horas
        String token = jwtUtil.generarToken(
            usuario.getCorreo(),
            usuario.getRol().name()  // .name() convierte el Enum a String: "ESTUDIANTE"
        );
 
        // PASO 5: Devolver el response con el token y los datos del usuario
        // El frontend guardará el token y usará el nombre y rol para la pantalla de inicio
        return new LoginResponse(token, usuario.getNombre(), usuario.getRol().name());
    }
    
}
