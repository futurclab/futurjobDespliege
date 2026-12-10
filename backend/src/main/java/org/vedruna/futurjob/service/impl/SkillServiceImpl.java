package org.vedruna.futurjob.service.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.SkillEntity;
import org.vedruna.futurjob.persistance.repository.SkillRepository;
import org.vedruna.futurjob.service.SkillService;

/**
 * Implementación de {@link SkillService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar el
 * repositorio.
 */
@Slf4j
@Service
@AllArgsConstructor
public class SkillServiceImpl implements SkillService {

  /** Repositorio de habilidades. */
  private final SkillRepository skillRepository;

  @Override
  public List<SkillEntity> getAllSkills() {
    log.info("Listando todas las habilidades");
    return skillRepository.findAll();
  }

  @Override
  public SkillEntity getSkillById(Integer id) {
    log.info("Buscando una habilidad con id {}", id);
    return skillRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Habilidad", id));
  }

  @Override
  public SkillEntity createSkill(SkillEntity skill) {
    log.info("Creando una habilidad '{}'", skill.getName());
    if (skillRepository.existsByName(skill.getName())) {
      throw new DuplicateResourceException("Habilidad", "nombre", skill.getName());
    }
    return skillRepository.save(skill);
  }

  @Override
  public SkillEntity updateSkill(Integer id, SkillEntity skill) {
    log.info("Editando una habilidad con id {}", id);
    SkillEntity existing = getSkillById(id);
    if (skillRepository.existsByNameAndSkillIdNot(skill.getName(), id)) {
      throw new DuplicateResourceException("Habilidad", "nombre", skill.getName());
    }
    existing.setName(skill.getName());
    return skillRepository.save(existing);
  }

  @Override
  public void deleteSkill(Integer id) {
    log.info("Borrando una habilidad con id {}", id);
    skillRepository.delete(getSkillById(id));
  }
}
