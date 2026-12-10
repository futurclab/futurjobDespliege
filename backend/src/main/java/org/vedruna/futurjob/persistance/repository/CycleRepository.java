package org.vedruna.futurjob.persistance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.CycleEntity;

/** Repositorio de acceso a datos de la entidad {@link CycleEntity}. */
@Repository
public interface CycleRepository extends JpaRepository<CycleEntity, Integer> {

  /**
   * Indica si existe un ciclo con ese nombre (se usa al crear para evitar duplicados).
   *
   * @param name nombre del ciclo.
   * @return {@code true} si ya existe.
   */
  boolean existsByName(String name);

  /**
   * Indica si otro ciclo distinto del indicado ya usa ese nombre (se usa al editar).
   *
   * @param name nombre del ciclo.
   * @param cycleId id del ciclo que se está editando, que se excluye de la búsqueda.
   * @return {@code true} si otro ciclo ya usa ese nombre.
   */
  boolean existsByNameAndCycleIdNot(String name, Integer cycleId);
}
