package org.vedruna.futurjob.persistance.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.RolEntity;

/** Repositorio de acceso a datos de la entidad {@link RolEntity}. */
@Repository
public interface RolRepository extends JpaRepository<RolEntity, Integer> {

  /**
   * Busca un rol por su nombre (por ejemplo, "USER", que se asigna al registrar usuarios).
   *
   * @param rolName nombre del rol.
   * @return el rol, si existe.
   */
  Optional<RolEntity> findByRolName(String rolName);

  /**
   * Indica si existe un rol con ese nombre (se usa al crear para evitar duplicados).
   *
   * @param rolName nombre del rol.
   * @return {@code true} si ya existe.
   */
  boolean existsByRolName(String rolName);

  /**
   * Indica si otro registro distinto del que se está editando ya usa ese nombre.
   *
   * @param rolName nombre del rol.
   * @param rolId id del rol que se está editando, que se excluye de la búsqueda.
   * @return {@code true} si otro registro ya usa ese nombre.
   */
  boolean existsByRolNameAndRolIdNot(String rolName, Integer rolId);
}
