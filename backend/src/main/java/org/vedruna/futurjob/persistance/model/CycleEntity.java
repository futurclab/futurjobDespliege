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
import lombok.Getter;
import lombok.Setter;

/** Entidad que representa un ciclo formativo (tabla {@code ciclo}) perteneciente a una rama. */
@Getter
@Setter
@Entity
@Table(name = "ciclo")
public class CycleEntity {

  /** Identificador único del ciclo (clave primaria autoincremental). */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idCiclo")
  Integer cycleId;

  /** Nombre del ciclo. No puede repetirse. */
  @Column(name = "nombre", nullable = false, unique = true)
  String name;

  /** Rama de estudios a la que pertenece el ciclo. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Rama_idRama", referencedColumnName = "idRama", nullable = false)
  BranchEntity branch;
}
