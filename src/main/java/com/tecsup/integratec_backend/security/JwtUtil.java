package com.tecsup.integratec_backend.security;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
 
import java.security.Key;
import java.util.Date;
 
// @Component hace que Spring Boot cree y maneje una sola instancia de esta clase
// Así puedes inyectarla con @Autowired en cualquier otro componente
@Component
public class JwtUtil {
    
    @Value("${jwt.secret}")
    private String secret;
 
    @Value("${jwt.expiration}")
    private long expirationMs;
 
    // Convierte el String SECRET en una Key criptográfica que la librería JJWT entiende
    // Se calcula una sola vez y se reutiliza
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
 
    // ─── MÉTODO 1: Generar un token ──────────────────────────────────────────
    // Recibe el correo y el rol del usuario después de un login exitoso
    // Devuelve un String con el token JWT (empieza con "eyJ...")
    public String generarToken(String correo, String rol) {
        return Jwts.builder()
            // setSubject = quién es el dueño del token (usamos el correo como identificador)
            .setSubject(correo)
            // claim = información adicional que guardamos dentro del token
            // El frontend puede leer el rol SIN llamar al backend decodificando el token
            .claim("rol", rol)
            // cuándo se generó el token
            .setIssuedAt(new Date())
            // cuándo expira = ahora + 8 horas
            .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
            // firmamos el token con nuestra clave secreta usando el algoritmo HS256
            // Esto garantiza que nadie puede modificar el token sin invalidarlo
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
            // genera el String final compacto: HEADER.PAYLOAD.SIGNATURE
            .compact();
    }
 
    // ─── MÉTODO 2: Extraer el correo del token ───────────────────────────────
    // Cuando llega una petición con token, necesitamos saber quién es el usuario
    // Este método decodifica el token y extrae el correo (Subject)
    public String extraerCorreo(String token) {
        return extraerClaims(token).getSubject();
    }
 
    // ─── MÉTODO 3: Extraer el rol del token ──────────────────────────────────
    public String extraerRol(String token) {
        // Los claims son todos los datos que guardamos dentro del token
        return extraerClaims(token).get("rol", String.class);
    }
 
    // ─── MÉTODO 4: Validar si el token es correcto ───────────────────────────
    // Devuelve true si el token:
    //   1. Fue firmado con nuestra clave secreta (no fue modificado)
    //   2. No ha expirado
    // Devuelve false si el token es inválido, expiró o fue manipulado
    public boolean validarToken(String token) {
        try {
            extraerClaims(token); // Si lanza excepción, el token es inválido
            return true;
        } catch (Exception e) {
            // Token inválido, expirado o manipulado
            return false;
        }
    }
 
    // ─── MÉTODO PRIVADO: Parsear y extraer todos los claims ──────────────────
    // Este es el método central — los demás métodos lo llaman
    // "Claims" = el contenido decodificado del token (correo, rol, fechas)
    private Claims extraerClaims(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(getSigningKey())  // usamos la misma clave para verificar
            .build()
            .parseClaimsJws(token)           // si el token fue alterado, lanza excepción aquí
            .getBody();
    }
    
}
