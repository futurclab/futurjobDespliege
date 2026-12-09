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
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad que representa una oferta de prácticas publicada por una empresa (tabla {@code oferta}).
 */
@Getter
@Setter
@Entity
@Table(name = "oferta")
public class OfferEntity {

  /** Identificador único de la oferta (clave primaria autoincremental). */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idOferta")
  Integer offerId;

  /** Título de la oferta. */
  @Column(name = "titulo", nullable = false)
  String title;

  /** Descripción general de la oferta. */
  @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
  String description;

  /** Tareas que realizará el estudiante en el día a día. */
  @Column(name = "tarea", nullable = false, columnDefinition = "TEXT")
  String tasks;

  /** Requisitos que debe cumplir el estudiante. */
  @Column(name = "requisito", nullable = false, columnDefinition = "TEXT")
  String requirements;

  /** Ciudad donde se realizan las prácticas. */
  @Column(name = "ciudad", nullable = false)
  String city;

  /** Indica si las prácticas son remuneradas. */
  @Column(name = "remuneracion", nullable = false)
  Boolean paid;

  /** Fecha de publicación de la oferta. */
  @Column(name = "fecha_publicacion", nullable = false)
  LocalDate publicationDate;

  /** Horario de las prácticas. */
  @Column(name = "horario", nullable = false, length = 50)
  String schedule;

  /** Estado de la oferta (por ejemplo activa o inactiva). */
  @Column(name = "estado", nullable = false)
  String status;

  /** Estado de moderación de la oferta (por ejemplo pendiente, aprobada o rechazada). */
  @Column(name = "estado_moredacion", nullable = false)
  String moderationStatus;

  /** Salario o bolsa de ayuda. Es opcional (puede ser nulo si no hay remuneración). */
  @Column(name = "salario", precision = 8, scale = 2)
  BigDecimal salary;

  /** Rama de estudios a la que va dirigida la oferta. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Rama_idRama", referencedColumnName = "idRama", nullable = false)
  BranchEntity branch;

  /** Empresa que publica la oferta. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(
      name = "Perfil_Empresa_idPerfil_Empresa",
      referencedColumnName = "idPerfil_Empresa",
      nullable = false)
  CompanyProfileEntity company;
}
