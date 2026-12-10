package org.vedruna.futurjob.persistance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Entidad que representa una rama de estudios (tabla {@code rama}), por ejemplo "Informática". */
@Getter
@Setter
@Entity
@Table(name = "rama")
public class BranchEntity {

  /** Identificador único de la rama (clave primaria autoincremental). */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idRama")
  Integer branchId;

  /** Nombre de la rama. No puede repetirse. */
  @Column(name = "nombre", nullable = false, unique = true)
  String name;
}
