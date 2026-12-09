package org.vedruna.futurjob.service.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.RolEntity;
import org.vedruna.futurjob.persistance.repository.RolRepository;
import org.vedruna.futurjob.service.RolService;

/**
 * Implementación de {@link RolService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar el
 * repositorio.
 */
@Slf4j
@Service
@AllArgsConstructor
public class RolServiceImpl implements RolService {

  /** Repositorio de roles. */
  private final RolRepository rolRepository;

  @Override
  public List<RolEntity> getAllRoles() {
    log.info("Listando todos los roles");
    return rolRepository.findAll();
  }

  @Override
  public RolEntity getRolById(Integer id) {
    log.info("Buscando un rol con id {}", id);
    return rolRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Rol", id));
  }

  @Override
  public RolEntity createRol(RolEntity rol) {
    log.info("Creando un rol '{}'", rol.getRolName());
    if (rolRepository.existsByRolName(rol.getRolName())) {
      throw new DuplicateResourceException("Rol", "nombre", rol.getRolName());
    }
    return rolRepository.save(rol);
  }

  @Override
  public RolEntity updateRol(Integer id, RolEntity rol) {
    log.info("Editando un rol con id {}", id);
    RolEntity existing = getRolById(id);
    if (rolRepository.existsByRolNameAndRolIdNot(rol.getRolName(), id)) {
      throw new DuplicateResourceException("Rol", "nombre", rol.getRolName());
    }
    existing.setRolName(rol.getRolName());
    return rolRepository.save(existing);
  }

  @Override
  public void deleteRol(Integer id) {
    log.info("Borrando un rol con id {}", id);
    rolRepository.delete(getRolById(id));
  }
}
