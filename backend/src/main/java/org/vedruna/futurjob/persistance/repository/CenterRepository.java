package org.vedruna.futurjob.persistance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.CenterEntity;

/** Repositorio de acceso a datos de la entidad {@link CenterEntity}. */
@Repository
public interface CenterRepository extends JpaRepository<CenterEntity, Integer> {

  /**
   * Indica si existe un centro con ese nombre (se usa al crear para evitar duplicados).
   *
   * @param name nombre del centro.
   * @return {@code true} si ya existe.
   */
  boolean existsByName(String name);

  /**
   * Indica si otro centro distinto del indicado ya usa ese nombre (se usa al editar).
   *
   * @param name nombre del centro.
   * @param centerId id del centro que se está editando, que se excluye de la búsqueda.
   * @return {@code true} si otro centro ya usa ese nombre.
   */
  boolean existsByNameAndCenterIdNot(String name, Integer centerId);
}
