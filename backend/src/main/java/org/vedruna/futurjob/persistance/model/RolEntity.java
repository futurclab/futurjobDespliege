package org.vedruna.futurjob.persistance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * Entidad que representa un rol de la aplicación (tabla {@code rol}).
 *
 * <p>Un rol puede estar asignado a muchos usuarios, pero cada usuario tiene un único rol.
 */
@Data
@Entity
@Table(name = "rol")
public class RolEntity {

  /** Identificador único del rol (clave primaria autoincremental). */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idRol")
  Integer rolId;

  /** Nombre del rol (por ejemplo ADMIN o USER). No puede repetirse. */
  @Column(name = "Nombre", nullable = false, unique = true)
  String rolName;

  /**
   * Usuarios que tienen este rol. Se excluye de {@code toString}, {@code equals} y {@code hashCode}
   * para evitar bucles infinitos con {@link UserEntity#getUserRol()}. No tiene cascada: borrar un
   * rol nunca borra a sus usuarios.
   */
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  @OneToMany(mappedBy = "userRol")
  List<UserEntity> users;
}
