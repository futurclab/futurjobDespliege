package org.vedruna.futurjob.persistance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Entidad que representa el perfil de un administrador (tabla {@code perfil_administradores}). */
@Getter
@Setter
@Entity
@Table(name = "perfil_administradores")
public class AdminProfileEntity {

  /** Identificador único del perfil (clave primaria autoincremental). */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idPerfil_Administradores")
  Integer adminProfileId;

  /** Nombre del administrador. */
  @Column(name = "nombre", nullable = false)
  String name;

  /** Apellidos del administrador. */
  @Column(name = "apellido", nullable = false)
  String surname;

  /** Usuario al que pertenece el perfil (relación 1:1). */
  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Usuario_idUsuario", referencedColumnName = "idUsuario", nullable = false)
  UserEntity user;
}
