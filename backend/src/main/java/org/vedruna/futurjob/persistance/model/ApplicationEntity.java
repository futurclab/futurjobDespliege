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
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad que representa la solicitud de un estudiante a una oferta (tabla {@code solicitudes}).
 */
@Getter
@Setter
@Entity
@Table(name = "solicitudes")
public class ApplicationEntity {

  /** Identificador único de la solicitud (clave primaria autoincremental). */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idSolicitud")
  Integer applicationId;

  /** Fecha en la que se envió la solicitud. */
  @Column(name = "fecha_solicitud", nullable = false)
  LocalDate applicationDate;

  /** Estado de la solicitud (por ejemplo pendiente, aceptada o rechazada). */
  @Column(name = "estado", nullable = false)
  String status;

  /** Mensaje que el estudiante envía a la empresa. */
  @Column(name = "mensaje", nullable = false, columnDefinition = "TEXT")
  String message;

  /** Oferta a la que se presenta la solicitud. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Oferta_idOferta", referencedColumnName = "idOferta", nullable = false)
  OfferEntity offer;

  /** Estudiante que envía la solicitud. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(
      name = "Perfil_Estudiantes_idPerfil_Estudiantes",
      referencedColumnName = "idPerfil_Estudiantes",
      nullable = false)
  StudentProfileEntity student;
}
