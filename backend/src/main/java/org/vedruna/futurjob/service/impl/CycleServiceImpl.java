package org.vedruna.futurjob.service.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.BranchEntity;
import org.vedruna.futurjob.persistance.model.CycleEntity;
import org.vedruna.futurjob.persistance.repository.BranchRepository;
import org.vedruna.futurjob.persistance.repository.CycleRepository;
import org.vedruna.futurjob.service.CycleService;

/**
 * Implementación de {@link CycleService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar los
 * repositorios.
 */
@Slf4j
@Service
@AllArgsConstructor
public class CycleServiceImpl implements CycleService {

  /** Repositorio de ciclos. */
  private final CycleRepository cycleRepository;

  /** Repositorio de ramas, para comprobar que la rama del ciclo existe. */
  private final BranchRepository branchRepository;

  @Override
  public List<CycleEntity> getAllCycles() {
    log.info("Listando todos los ciclos");
    return cycleRepository.findAll();
  }

  @Override
  public CycleEntity getCycleById(Integer id) {
    log.info("Buscando el ciclo con id {}", id);
    return cycleRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Ciclo", id));
  }

  @Override
  public CycleEntity createCycle(CycleEntity cycle, Integer branchId) {
    log.info("Creando el ciclo '{}' en la rama {}", cycle.getName(), branchId);
    if (cycleRepository.existsByName(cycle.getName())) {
      throw new DuplicateResourceException("Ciclo", "nombre", cycle.getName());
    }
    cycle.setBranch(findBranch(branchId));
    return cycleRepository.save(cycle);
  }

  @Override
  public CycleEntity updateCycle(Integer id, CycleEntity cycle, Integer branchId) {
    log.info("Editando el ciclo con id {}", id);
    CycleEntity existing = getCycleById(id);
    if (cycleRepository.existsByNameAndCycleIdNot(cycle.getName(), id)) {
      throw new DuplicateResourceException("Ciclo", "nombre", cycle.getName());
    }
    existing.setName(cycle.getName());
    existing.setBranch(findBranch(branchId));
    return cycleRepository.save(existing);
  }

  @Override
  public void deleteCycle(Integer id) {
    log.info("Borrando el ciclo con id {}", id);
    cycleRepository.delete(getCycleById(id));
  }

  /**
   * Busca una rama por id.
   *
   * @param branchId id de la rama.
   * @return la rama encontrada.
   * @throws ResourceNotFoundException si la rama no existe.
   */
  private BranchEntity findBranch(Integer branchId) {
    return branchRepository
        .findById(branchId)
        .orElseThrow(() -> new ResourceNotFoundException("Rama", branchId));
  }
}
