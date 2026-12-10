package org.vedruna.futurjob.persistance.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.ApplicationEntity;

/** Repositorio de acceso a datos de la entidad {@link ApplicationEntity}. */
@Repository
public interface ApplicationRepository extends JpaRepository<ApplicationEntity, Integer> {
  /**
   * Busca la solicitud de un estudiante a una oferta. Un estudiante solo puede solicitar una vez
   * cada oferta.
   *
   * @param offerId id de la oferta.
   * @param studentId id del perfil de estudiante.
   * @return la solicitud, si existe.
   */
  Optional<ApplicationEntity> findByOfferOfferIdAndStudentStudentProfileId(
      Integer offerId, Integer studentId);
}
