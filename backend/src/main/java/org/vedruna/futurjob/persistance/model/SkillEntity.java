package org.vedruna.futurjob.persistance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Entidad que representa una habilidad o conocimiento (tabla {@code habilidad}). */
@Getter
@Setter
@Entity
@Table(name = "habilidad")
public class SkillEntity {

  /** Identificador único de la habilidad (clave primaria autoincremental). */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idHabilidad")
  Integer skillId;

  /** Nombre de la habilidad. No puede repetirse. */
  @Column(name = "nombre", nullable = false, unique = true)
  String name;
}
