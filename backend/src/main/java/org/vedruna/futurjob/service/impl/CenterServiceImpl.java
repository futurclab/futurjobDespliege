package org.vedruna.futurjob.service.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.CenterEntity;
import org.vedruna.futurjob.persistance.repository.CenterRepository;
import org.vedruna.futurjob.service.CenterService;

/**
 * Implementación de {@link CenterService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar el
 * repositorio.
 */
@Slf4j
@Service
@AllArgsConstructor
public class CenterServiceImpl implements CenterService {

  /** Repositorio de centros. */
  private final CenterRepository centerRepository;

  @Override
  public List<CenterEntity> getAllCenters() {
    log.info("Listando todos los centros");
    return centerRepository.findAll();
  }

  @Override
  public CenterEntity getCenterById(Integer id) {
    log.info("Buscando el centro con id {}", id);
    return centerRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Centro", id));
  }

  @Override
  public CenterEntity createCenter(CenterEntity center) {
    log.info("Creando el centro '{}'", center.getName());
    if (centerRepository.existsByName(center.getName())) {
      throw new DuplicateResourceException("Centro", "nombre", center.getName());
    }
    return centerRepository.save(center);
  }

  @Override
  public CenterEntity updateCenter(Integer id, CenterEntity center) {
    log.info("Editando el centro con id {}", id);
    CenterEntity existing = getCenterById(id);
    if (centerRepository.existsByNameAndCenterIdNot(center.getName(), id)) {
      throw new DuplicateResourceException("Centro", "nombre", center.getName());
    }
    existing.setName(center.getName());
    existing.setCity(center.getCity());
    existing.setContactEmail(center.getContactEmail());
    return centerRepository.save(existing);
  }

  @Override
  public void deleteCenter(Integer id) {
    log.info("Borrando el centro con id {}", id);
    centerRepository.delete(getCenterById(id));
  }
}
