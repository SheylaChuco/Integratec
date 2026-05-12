package com.tecsup.integratec_backend.security;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
 
import java.util.List;
 
// @Configuration indica que esta clase define beans (componentes) de Spring
// @EnableWebSecurity activa la seguridad web de Spring Security
@Configuration
@EnableWebSecurity
public class SecurityConfig {
     // ─── BEAN 1: Configuración principal de seguridad ────────────────────────
    // @Bean hace que Spring Boot registre este método y lo gestione automáticamente
    // HttpSecurity es el objeto que configura qué rutas son públicas y cuáles protegidas
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Desactivar CSRF (Cross-Site Request Forgery)
            // CSRF es una protección para formularios HTML tradicionales
            // En APIs REST con JWT no se usa — el token JWT ya cumple esa función
            .csrf(csrf -> csrf.disable())
 
            // Configurar CORS usando el bean que definimos más abajo
            // Sin esto, el navegador bloquea las peticiones del frontend al backend
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
 
            // Definir qué rutas son públicas y cuáles requieren autenticación
            .authorizeHttpRequests(auth -> auth
                // RUTAS PÚBLICAS: cualquiera puede acceder sin token
                // Usamos "/**" al final para incluir subrutas también
                .requestMatchers("/api/auth/**").permitAll()
 
                // TODAS LAS DEMÁS RUTAS: requieren token JWT válido
                // El filtro JWT (que agregaremos después) verifica el token
                .anyRequest().authenticated()
            )
 
            // Configurar la sesión como STATELESS (sin estado)
            // En REST APIs con JWT no usamos sesiones del servidor
            // Cada petición lleva su propio token — el servidor no recuerda al usuario
            // Esto hace el backend escalable (puede correr en múltiples servidores)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            );
 
        return http.build();
    }
 
    // ─── BEAN 2: Configuración de CORS ───────────────────────────────────────
    // CORS = Cross-Origin Resource Sharing
    // El problema: el frontend corre en localhost:5173 (React/Vite)
    //              el backend corre en localhost:8080 (Spring Boot)
    // El navegador considera esto "orígenes distintos" y bloquea las peticiones por seguridad
    // Esta configuración le dice al navegador: "está bien, confía en esos orígenes"
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
 
        // Orígenes permitidos — agrega aquí todos los que necesites:
        // - localhost:5173 es Vite (React en desarrollo)
        // - localhost:3000 es Create React App (por si acaso)
        // - 10.0.2.2 es el emulador de Android apuntando a tu PC
        config.setAllowedOrigins(List.of(
            "http://localhost:5173",
            "http://localhost:3000",
            "http://10.0.2.2:8080"
        ));
 
        // Métodos HTTP permitidos
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
 
        // Headers que el frontend puede enviar
        // "Authorization" es el header donde va el token JWT: "Bearer eyJ..."
        config.setAllowedHeaders(List.of("*"));
 
        // Permite que el frontend envíe cookies y credenciales
        config.setAllowCredentials(true);
 
        // Aplicar esta configuración a TODAS las rutas del backend
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
 
    // ─── BEAN 3: Encriptador de contraseñas ──────────────────────────────────
    // BCrypt es el algoritmo estándar para encriptar contraseñas
    // Características importantes:
    //   - Es un hash de una sola vía: no se puede "desencriptar"
    //   - Agrega "sal" aleatoria: la misma contraseña genera hashes distintos cada vez
    //   - Es lento a propósito: dificulta los ataques de fuerza bruta
    // El AuthService usará este bean para encriptar antes de guardar
    // y para comparar la contraseña ingresada con el hash guardado en la BD
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
