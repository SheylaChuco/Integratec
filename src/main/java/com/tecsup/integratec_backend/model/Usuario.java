package com.tecsup.integratec_backend.model;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
// @Entity le dice a Spring Boot que esta clase representa una tabla en la base de datos
// Cada objeto Usuario que crees en Java se guardará como una fila en la tabla "usuarios"
@Entity
 
// @Table(name="usuarios") indica exactamente qué tabla de PostgreSQL corresponde a esta clase
// Debe coincidir con el nombre que usaste en el CREATE TABLE
@Table(name = "usuarios")
 
// @Data es de Lombok — genera automáticamente getters, setters, toString y equals
// Sin Lombok tendrías que escribir 30+ líneas de código repetitivo a mano
@Data
 
// @NoArgsConstructor genera un constructor vacío: new Usuario()
// JPA (Hibernate) lo necesita obligatoriamente para poder crear objetos desde la BD
@NoArgsConstructor
 
// @AllArgsConstructor genera un constructor con todos los campos como parámetros
@AllArgsConstructor
public class Usuario {
     // @Id marca este campo como la clave primaria (equivale a PRIMARY KEY en SQL)
    @Id
 
    // @GeneratedValue indica que el valor se genera automáticamente
    // IDENTITY significa que PostgreSQL lo incrementa solo (equivale a SERIAL en SQL)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    // @Column define cómo se llama la columna en la BD y sus restricciones
    // nullable = false equivale a NOT NULL en SQL
    @Column(nullable = false, length = 100)
    private String nombre;
 
    // unique = true equivale a UNIQUE en SQL
    // Evita que dos estudiantes tengan el mismo código
    @Column(name = "codigo_estudiante", unique = true, nullable = false, length = 20)
    private String codigoEstudiante;
 
    // El correo también debe ser único — un correo por cuenta
    @Column(unique = true, nullable = false, length = 150)
    private String correo;
 
    // Aquí se guarda la contraseña YA ENCRIPTADA con BCrypt
    // Nunca se guarda la contraseña original en texto plano
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;
 
    // @Enumerated indica que este campo usa un tipo enumerado (valores fijos permitidos)
    // EnumType.STRING guarda el texto "ESTUDIANTE" o "ADMIN" en la BD
    // (si usaras EnumType.ORDINAL guardaría 0 o 1, lo cual es confuso — evítalo)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol = Rol.ESTUDIANTE; // Por defecto todo nuevo registro es ESTUDIANTE
 
    // Campo booleano — indica si la cuenta está activa o fue deshabilitada
    // DEFAULT TRUE en SQL, aquí se hace con el valor inicial = true
    @Column(nullable = false)
    private Boolean activo = true;
 
    // @Column(updatable = false) significa que este valor se asigna al crear
    // el registro y nunca más se puede modificar desde el código
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;
 
    // @PrePersist es un método que JPA ejecuta JUSTO ANTES de guardar
    // el objeto en la BD por primera vez — es el momento perfecto para
    // asignar la fecha actual automáticamente sin que el programador tenga que hacerlo
    @PrePersist
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
    }
 
    // Enum interno que define los roles posibles del sistema
    // Al estar aquí dentro, se usa como: Usuario.Rol.ESTUDIANTE o Usuario.Rol.ADMIN
    public enum Rol {
        ESTUDIANTE,
        ADMIN
    }
    
}
