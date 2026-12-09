package org.vedruna.futurjob.service.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.OfferEntity;
import org.vedruna.futurjob.persistance.repository.BranchRepository;
import org.vedruna.futurjob.persistance.repository.CompanyProfileRepository;
import org.vedruna.futurjob.persistance.repository.OfferRepository;
import org.vedruna.futurjob.service.OfferService;

/**
 * Implementación de {@link OfferService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar los
 * repositorios.
 */
@Slf4j
@Service
@AllArgsConstructor
public class OfferServiceImpl implements OfferService {

  /** Repositorio de ofertas. */
  private final OfferRepository offerRepository;

  /** Repositorio para comprobar que existe la rama a la que pertenece la oferta. */
  private final BranchRepository branchRepository;

  /** Repositorio para comprobar que existe la empresa que publica la oferta. */
  private final CompanyProfileRepository companyProfileRepository;

  @Override
  public List<OfferEntity> getAllOffers() {
    log.info("Listando todos los registros de ofertas");
    return offerRepository.findAll();
  }

  @Override
  public OfferEntity getOfferById(Integer id) {
    log.info("Buscando una oferta con id {}", id);
    return offerRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Oferta", id));
  }

  @Override
  public OfferEntity createOffer(OfferEntity offer, Integer branchId, Integer companyId) {
    log.info("Creando una oferta");
    assignRelations(offer, branchId, companyId);
    return offerRepository.save(offer);
  }

  @Override
  public OfferEntity updateOffer(
      Integer id, OfferEntity offer, Integer branchId, Integer companyId) {
    log.info("Editando una oferta con id {}", id);
    OfferEntity existing = getOfferById(id);
    existing.setTitle(offer.getTitle());
    existing.setDescription(offer.getDescription());
    existing.setTasks(offer.getTasks());
    existing.setRequirements(offer.getRequirements());
    existing.setCity(offer.getCity());
    existing.setPaid(offer.getPaid());
    existing.setPublicationDate(offer.getPublicationDate());
    existing.setSchedule(offer.getSchedule());
    existing.setStatus(offer.getStatus());
    existing.setModerationStatus(offer.getModerationStatus());
    existing.setSalary(offer.getSalary());
    assignRelations(existing, branchId, companyId);
    return offerRepository.save(existing);
  }

  @Override
  public void deleteOffer(Integer id) {
    log.info("Borrando una oferta con id {}", id);
    offerRepository.delete(getOfferById(id));
  }

  /**
   * Busca las relaciones por id y las asigna al registro.
   *
   * @param offer registro al que se asignan las relaciones.
   * @param branchId id de la rama a la que pertenece la oferta.
   * @param companyId id de la empresa que publica la oferta.
   * @throws ResourceNotFoundException si alguna de las relaciones no existe.
   */
  private void assignRelations(OfferEntity offer, Integer branchId, Integer companyId) {
    offer.setBranch(
        branchRepository
            .findById(branchId)
            .orElseThrow(() -> new ResourceNotFoundException("Rama", branchId)));
    offer.setCompany(
        companyProfileRepository
            .findById(companyId)
            .orElseThrow(() -> new ResourceNotFoundException("Perfil de empresa", companyId)));
  }
}
