package org.vedruna.futurjob.persistance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.BranchEntity;

/** Repositorio de acceso a datos de la entidad {@link BranchEntity}. */
@Repository
public interface BranchRepository extends JpaRepository<BranchEntity, Integer> {

  /**
   * Indica si existe una rama con ese nombre (se usa al crear para evitar duplicados).
   *
   * @param name nombre de la rama.
   * @return {@code true} si ya existe.
   */
  boolean existsByName(String name);

  /**
   * Indica si otro registro distinto del que se está editando ya usa ese nombre.
   *
   * @param name nombre de la rama.
   * @param branchId id de la rama que se está editando, que se excluye de la búsqueda.
   * @return {@code true} si otro registro ya usa ese nombre.
   */
  boolean existsByNameAndBranchIdNot(String name, Integer branchId);
}
