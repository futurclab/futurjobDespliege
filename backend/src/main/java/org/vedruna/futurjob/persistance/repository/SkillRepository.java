package org.vedruna.futurjob.persistance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.SkillEntity;

/** Repositorio de acceso a datos de la entidad {@link SkillEntity}. */
@Repository
public interface SkillRepository extends JpaRepository<SkillEntity, Integer> {

  /**
   * Indica si existe una habilidad con ese nombre (se usa al crear para evitar duplicados).
   *
   * @param name nombre de la habilidad.
   * @return {@code true} si ya existe.
   */
  boolean existsByName(String name);

  /**
   * Indica si otro registro distinto del que se está editando ya usa ese nombre.
   *
   * @param name nombre de la habilidad.
   * @param skillId id de la habilidad que se está editando, que se excluye de la búsqueda.
   * @return {@code true} si otro registro ya usa ese nombre.
   */
  boolean existsByNameAndSkillIdNot(String name, Integer skillId);
}
