package org.vedruna.futurjob.persistance.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.CompanyProfileEntity;

/** Repositorio de acceso a datos de la entidad {@link CompanyProfileEntity}. */
@Repository
public interface CompanyProfileRepository extends JpaRepository<CompanyProfileEntity, Integer> {

  /**
   * Busca una empresa por su nombre (único).
   *
   * @param name nombre de la empresa.
   * @return la empresa, si existe.
   */
  Optional<CompanyProfileEntity> findByName(String name);

  /**
   * Busca una empresa por su CIF (único).
   *
   * @param cif CIF de la empresa.
   * @return la empresa, si existe.
   */
  Optional<CompanyProfileEntity> findByCif(String cif);

  /**
   * Busca una empresa por su sitio web (único).
   *
   * @param website sitio web de la empresa.
   * @return la empresa, si existe.
   */
  Optional<CompanyProfileEntity> findByWebsite(String website);

  /**
   * Busca una empresa por su teléfono (único).
   *
   * @param phone teléfono de la empresa.
   * @return la empresa, si existe.
   */
  Optional<CompanyProfileEntity> findByPhone(String phone);

  /**
   * Busca el perfil de empresa asociado a un usuario. Cada usuario solo puede tener uno.
   *
   * @param userId id del usuario.
   * @return el perfil, si existe.
   */
  Optional<CompanyProfileEntity> findByUserUserId(Integer userId);
}
