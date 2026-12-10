package org.vedruna.futurjob.persistance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

/** Entidad que representa el perfil de un estudiante (tabla {@code perfil_estudiantes}). */
@Getter
@Setter
@Entity
@Table(name = "perfil_estudiantes")
public class StudentProfileEntity {

  /** Identificador único del perfil (clave primaria autoincremental). */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idPerfil_Estudiantes")
  Integer studentProfileId;

  /** Nombre del estudiante. */
  @Column(name = "nombre", nullable = false)
  String name;

  /** Apellidos del estudiante. */
  @Column(name = "apellido", nullable = false)
  String surname;

  /** Ruta o nombre del archivo del currículum. */
  @Column(name = "cv_archivo", nullable = false, length = 200)
  String cvFile;

  /** Ciudad de residencia del estudiante. */
  @Column(name = "ciudad", nullable = false)
  String city;

  /** Disponibilidad horaria del estudiante para realizar las prácticas. */
  @Column(name = "disponibilidad_horaria", nullable = false, length = 100)
  String availability;

  /** Texto de presentación del estudiante. */
  @Column(name = "presentacion", nullable = false, columnDefinition = "TEXT")
  String presentation;

  /** Usuario al que pertenece el perfil (relación 1:1). */
  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Usuario_idUsuario", referencedColumnName = "idUsuario", nullable = false)
  UserEntity user;

  /** Ciclo formativo que estudia. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Ciclo_idCiclo", referencedColumnName = "idCiclo", nullable = false)
  CycleEntity cycle;

  /** Centro educativo en el que estudia. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Centro_idCentro", referencedColumnName = "idCentro", nullable = false)
  CenterEntity center;

  /** Habilidades del estudiante (relación N:M mediante la tabla {@code estudiante_habilidad}). */
  @ManyToMany
  @JoinTable(
      name = "estudiante_habilidad",
      joinColumns = @JoinColumn(name = "Perfil_Estudiantes_idPerfil_Estudiantes"),
      inverseJoinColumns = @JoinColumn(name = "Habilidad_idHabilidad"))
  Set<SkillEntity> skills = new HashSet<>();
}
