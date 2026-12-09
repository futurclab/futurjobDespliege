package org.vedruna.futurjob.service.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.ApplicationEntity;
import org.vedruna.futurjob.persistance.repository.ApplicationRepository;
import org.vedruna.futurjob.persistance.repository.OfferRepository;
import org.vedruna.futurjob.persistance.repository.StudentProfileRepository;
import org.vedruna.futurjob.service.ApplicationService;

/**
 * Implementación de {@link ApplicationService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar los
 * repositorios.
 */
@Slf4j
@Service
@AllArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

  /** Repositorio de solicitudes. */
  private final ApplicationRepository applicationRepository;

  /** Repositorio para comprobar que existe la oferta a la que se postula. */
  private final OfferRepository offerRepository;

  /** Repositorio para comprobar que existe el estudiante que se postula. */
  private final StudentProfileRepository studentProfileRepository;

  @Override
  public List<ApplicationEntity> getAllApplications() {
    log.info("Listando todos los registros de solicitudes");
    return applicationRepository.findAll();
  }

  @Override
  public ApplicationEntity getApplicationById(Integer id) {
    log.info("Buscando una solicitud con id {}", id);
    return applicationRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Solicitud", id));
  }

  @Override
  public ApplicationEntity createApplication(
      ApplicationEntity application, Integer offerId, Integer studentId) {
    log.info("Creando una solicitud");
    ensureNotAlreadyApplied(offerId, studentId, null);
    assignRelations(application, offerId, studentId);
    return applicationRepository.save(application);
  }

  @Override
  public ApplicationEntity updateApplication(
      Integer id, ApplicationEntity application, Integer offerId, Integer studentId) {
    log.info("Editando una solicitud con id {}", id);
    ApplicationEntity existing = getApplicationById(id);
    ensureNotAlreadyApplied(offerId, studentId, id);
    existing.setApplicationDate(application.getApplicationDate());
    existing.setStatus(application.getStatus());
    existing.setMessage(application.getMessage());
    assignRelations(existing, offerId, studentId);
    return applicationRepository.save(existing);
  }

  @Override
  public void deleteApplication(Integer id) {
    log.info("Borrando una solicitud con id {}", id);
    applicationRepository.delete(getApplicationById(id));
  }

  /**
   * Comprueba que el estudiante no haya solicitado ya esa oferta (en otra solicitud distinta de la
   * que se edita).
   *
   * @param offerId id de la oferta.
   * @param studentId id del perfil de estudiante.
   * @param currentId id de la solicitud que se está editando, o {@code null} si se está creando.
   * @throws DuplicateResourceException si el estudiante ya solicitó esa oferta.
   */
  private void ensureNotAlreadyApplied(Integer offerId, Integer studentId, Integer currentId) {
    applicationRepository
        .findByOfferOfferIdAndStudentStudentProfileId(offerId, studentId)
        .filter(found -> !found.getApplicationId().equals(currentId))
        .ifPresent(
            found -> {
              throw new DuplicateResourceException(
                  "Solicitud", "oferta y estudiante", offerId + " / " + studentId);
            });
  }

  /**
   * Busca las relaciones por id y las asigna al registro.
   *
   * @param application registro al que se asignan las relaciones.
   * @param offerId id de la oferta a la que se postula.
   * @param studentId id de el estudiante que se postula.
   * @throws ResourceNotFoundException si alguna de las relaciones no existe.
   */
  private void assignRelations(ApplicationEntity application, Integer offerId, Integer studentId) {
    application.setOffer(
        offerRepository
            .findById(offerId)
            .orElseThrow(() -> new ResourceNotFoundException("Oferta", offerId)));
    application.setStudent(
        studentProfileRepository
            .findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Perfil de estudiante", studentId)));
  }
}
