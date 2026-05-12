package com.tecsup.integratec_backend.repository;
import com.tecsup.integratec_backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
 
// @Repository marca esta interfaz como componente de acceso a datos
// Spring Boot la detecta automáticamente al arrancar
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
 
    // Spring Data JPA lee el nombre del método y genera el SQL automáticamente
    // "findBy" + "Correo" → SELECT * FROM usuarios WHERE correo = ?
    // Optional<> significa que puede devolver un resultado o estar vacío (no lanza NullPointerException)
    // Lo usaremos en el login para buscar al usuario por su correo
    Optional<Usuario> findByCorreo(String correo);
 
    // Genera: SELECT COUNT(*) > 0 FROM usuarios WHERE correo = ?
    // Lo usaremos en el registro para verificar si el correo ya está en uso
    // antes de intentar guardarlo (evitar el error de UNIQUE constraint)
    boolean existsByCorreo(String correo);
 
    // Genera: SELECT COUNT(*) > 0 FROM usuarios WHERE codigo_estudiante = ?
    // Lo usaremos en el registro para verificar si el código ya está en uso
    boolean existsByCodigoEstudiante(String codigoEstudiante);
}
