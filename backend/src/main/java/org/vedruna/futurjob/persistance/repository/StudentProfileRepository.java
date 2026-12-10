package org.vedruna.futurjob.persistance.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;

/** Repositorio de acceso a datos de la entidad {@link StudentProfileEntity}. */
@Repository
public interface StudentProfileRepository extends JpaRepository<StudentProfileEntity, Integer> {

  /**
   * Busca el perfil de estudiante asociado a un usuario. Cada usuario solo puede tener uno.
   *
   * @param userId id del usuario.
   * @return el perfil, si existe.
   */
  Optional<StudentProfileEntity> findByUserUserId(Integer userId);
}
