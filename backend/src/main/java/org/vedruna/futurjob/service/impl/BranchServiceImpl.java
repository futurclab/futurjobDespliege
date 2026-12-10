package org.vedruna.futurjob.service.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.BranchEntity;
import org.vedruna.futurjob.persistance.repository.BranchRepository;
import org.vedruna.futurjob.service.BranchService;

/**
 * Implementación de {@link BranchService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar el
 * repositorio.
 */
@Slf4j
@Service
@AllArgsConstructor
public class BranchServiceImpl implements BranchService {

  /** Repositorio de ramas. */
  private final BranchRepository branchRepository;

  @Override
  public List<BranchEntity> getAllBranches() {
    log.info("Listando todas las ramas");
    return branchRepository.findAll();
  }

  @Override
  public BranchEntity getBranchById(Integer id) {
    log.info("Buscando una rama con id {}", id);
    return branchRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Rama", id));
  }

  @Override
  public BranchEntity createBranch(BranchEntity branch) {
    log.info("Creando una rama '{}'", branch.getName());
    if (branchRepository.existsByName(branch.getName())) {
      throw new DuplicateResourceException("Rama", "nombre", branch.getName());
    }
    return branchRepository.save(branch);
  }

  @Override
  public BranchEntity updateBranch(Integer id, BranchEntity branch) {
    log.info("Editando una rama con id {}", id);
    BranchEntity existing = getBranchById(id);
    if (branchRepository.existsByNameAndBranchIdNot(branch.getName(), id)) {
      throw new DuplicateResourceException("Rama", "nombre", branch.getName());
    }
    existing.setName(branch.getName());
    return branchRepository.save(existing);
  }

  @Override
  public void deleteBranch(Integer id) {
    log.info("Borrando una rama con id {}", id);
    branchRepository.delete(getBranchById(id));
  }
}
