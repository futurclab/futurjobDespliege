package org.vedruna.futurjob.persistance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import lombok.Data;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Entidad que representa un usuario y sus detalles de seguridad (tabla {@code usuario}).
 *
 * <p>Implementa {@link UserDetails} para que Spring Security pueda autenticarlo directamente.
 */
@Data
@Entity
@Table(name = "usuario")
public class UserEntity implements UserDetails {

  /** Identificador único del usuario (clave primaria autoincremental). */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idUsuario")
  Integer userId;

  /** Nombre de usuario con el que se inicia sesión. Es único. */
  @Column(name = "nombre_usuario", unique = true, nullable = false)
  String username;

  /** Correo electrónico del usuario. Es único. */
  @Column(name = "gmail", unique = true, nullable = false)
  String email;

  /** Contraseña cifrada con BCrypt. Nunca se debe exponer en un DTO ni en los logs. */
  @ToString.Exclude
  @Column(name = "contrasena", nullable = false)
  String password;

  /** Fecha en la que el usuario se inscribió en la plataforma. */
  @Column(name = "fecha_inscrito", nullable = false)
  LocalDate createDate;

  /** Fecha a partir de la cual la cuenta se considera expirada. */
  @Column(name = "fecha_expiracion_cuenta", nullable = false)
  LocalDate accountExpirationDate;

  /** Indica si la cuenta está bloqueada (columna {@code bloqueado}). */
  @Column(name = "bloqueado", nullable = false)
  Boolean isLocked;

  /** Fecha a partir de la cual las credenciales (contraseña) se consideran expiradas. */
  @Column(name = "fecha_expiracion_credenciales", nullable = false)
  LocalDate credentialsExpirationDate;

  /** Indica si la cuenta está activa (columna {@code activo}). */
  @Column(name = "activo", nullable = false)
  Boolean isEnabled;

  /**
   * Rol del usuario. Se carga EAGER para que esté disponible al construir las autoridades de Spring
   * Security sin necesidad de una sesión de Hibernate abierta.
   */
  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "Rol_idRol", referencedColumnName = "idRol", nullable = false)
  RolEntity userRol;

  /**
   * Devuelve las autoridades del usuario a partir de su rol, con el prefijo {@code ROLE_}.
   *
   * @return lista con una única autoridad, o vacía si el usuario no tiene rol.
   */
  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    if (this.userRol == null || this.userRol.getRolName() == null) {
      return Collections.emptyList();
    }
    String authorityName = "ROLE_" + this.userRol.getRolName().toUpperCase();
    return List.of(new SimpleGrantedAuthority(authorityName));
  }

  /**
   * Indica si la cuenta no ha expirado.
   *
   * @return {@code true} si hoy es anterior a la fecha de expiración de la cuenta.
   */
  @Override
  public boolean isAccountNonExpired() {
    return accountExpirationDate == null || LocalDate.now().isBefore(accountExpirationDate);
  }

  /**
   * Indica si la cuenta no está bloqueada.
   *
   * @return {@code true} si la cuenta no está bloqueada.
   */
  @Override
  public boolean isAccountNonLocked() {
    return !Boolean.TRUE.equals(isLocked);
  }

  /**
   * Indica si las credenciales no han expirado.
   *
   * @return {@code true} si hoy es anterior a la fecha de expiración de las credenciales.
   */
  @Override
  public boolean isCredentialsNonExpired() {
    return credentialsExpirationDate == null || LocalDate.now().isBefore(credentialsExpirationDate);
  }

  /**
   * Indica si la cuenta está habilitada.
   *
   * @return {@code true} si la cuenta está activa.
   */
  @Override
  public boolean isEnabled() {
    return Boolean.TRUE.equals(isEnabled);
  }
}
