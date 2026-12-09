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

/** Entidad que representa el perfil de una empresa (tabla {@code perfil_empresa}). */
@Getter
@Setter
@Entity
@Table(name = "perfil_empresa")
public class CompanyProfileEntity {

  /** Identificador único del perfil (clave primaria autoincremental). */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idPerfil_Empresa")
  Integer companyProfileId;

  /** Nombre de la empresa. No puede repetirse. */
  @Column(name = "Nombre", nullable = false, unique = true)
  String name;

  /** Sector de actividad de la empresa. */
  @Column(name = "sector", nullable = false)
  String sector;

  /** Sitio web de la empresa. No puede repetirse. */
  @Column(name = "sitio_web", nullable = false, unique = true)
  String website;

  /** Ciudad donde se encuentra la empresa. */
  @Column(name = "ciudad", nullable = false)
  String city;

  /** Descripción de la empresa. */
  @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
  String description;

  /** Código de identificación fiscal. No puede repetirse. */
  @Column(name = "cif", nullable = false, unique = true, length = 15)
  String cif;

  /** Teléfono de contacto. No puede repetirse. */
  @Column(name = "telefono", nullable = false, unique = true)
  String phone;

  /** Dirección postal de la empresa. */
  @Column(name = "direccion", nullable = false)
  String address;

  /** Usuario al que pertenece el perfil (relación 1:1). */
  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Usuario_idUsuario", referencedColumnName = "idUsuario", nullable = false)
  UserEntity user;
}
