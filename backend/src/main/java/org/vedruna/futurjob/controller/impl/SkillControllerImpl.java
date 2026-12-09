package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.SkillController;
import org.vedruna.futurjob.controller.converter.SkillConverter;
import org.vedruna.futurjob.controller.dto.SkillDto;
import org.vedruna.futurjob.service.SkillService;

/** Implementación de {@link SkillController}: convierte DTO a entidad y delega en el servicio. */
@CrossOrigin
@RestController
@AllArgsConstructor
public class SkillControllerImpl implements SkillController {

  /** Servicio con la lógica de habilidades. */
  private final SkillService skillService;

  /** Converter entre entidad y DTO. */
  private final SkillConverter skillConverter;

  @Override
  public ResponseEntity<List<SkillDto>> getAll() {
    return ResponseEntity.ok(skillConverter.toDtoList(skillService.getAllSkills()));
  }

  @Override
  public ResponseEntity<SkillDto> getById(Integer id) {
    return ResponseEntity.ok(skillConverter.toDto(skillService.getSkillById(id)));
  }

  @Override
  public ResponseEntity<SkillDto> create(SkillDto dto) {
    SkillDto created = skillConverter.toDto(skillService.createSkill(skillConverter.toEntity(dto)));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @Override
  public ResponseEntity<SkillDto> update(Integer id, SkillDto dto) {
    return ResponseEntity.ok(
        skillConverter.toDto(skillService.updateSkill(id, skillConverter.toEntity(dto))));
  }

  @Override
  public ResponseEntity<Void> delete(Integer id) {
    skillService.deleteSkill(id);
    return ResponseEntity.noContent().build();
  }
}
