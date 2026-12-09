package org.vedruna.futurjob.persistance.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.UserEntity;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Integer> {

  /** Busca un usuario por su nombre de usuario. */
  Optional<UserEntity> findByUsername(String username);

  /** Indica si ya existe un usuario con ese nombre de usuario. */
  boolean existsByUsername(String username);

  /** Indica si ya existe un usuario con ese email. */
  boolean existsByEmail(String email);
}
