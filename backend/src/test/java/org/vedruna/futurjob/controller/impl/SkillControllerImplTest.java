package org.vedruna.futurjob.controller.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.vedruna.futurjob.controller.converter.SkillConverter;
import org.vedruna.futurjob.controller.dto.SkillDto;
import org.vedruna.futurjob.persistance.model.SkillEntity;
import org.vedruna.futurjob.service.SkillService;

@ExtendWith(MockitoExtension.class)
class SkillControllerImplTest {

  @Mock private SkillService service;

  @Mock private SkillConverter converter;

  @InjectMocks private SkillControllerImpl controller;

  @Test
  void getAll_returns200WithDtos() {
    List<SkillEntity> entities = List.of(new SkillEntity());
    List<SkillDto> dtos = List.of(new SkillDto());
    when(service.getAllSkills()).thenReturn(entities);
    when(converter.toDtoList(entities)).thenReturn(dtos);

    ResponseEntity<List<SkillDto>> response = controller.getAll();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(dtos, response.getBody());
  }

  @Test
  void getById_returns200WithDto() {
    SkillEntity entity = new SkillEntity();
    SkillDto dto = new SkillDto();
    when(service.getSkillById(1)).thenReturn(entity);
    when(converter.toDto(entity)).thenReturn(dto);

    ResponseEntity<SkillDto> response = controller.getById(1);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(dto, response.getBody());
  }

  @Test
  void create_returns201WithCreatedDto() {
    SkillDto input = new SkillDto();
    SkillEntity toSave = new SkillEntity();
    SkillEntity saved = new SkillEntity();
    SkillDto output = new SkillDto();
    when(converter.toEntity(input)).thenReturn(toSave);
    when(service.createSkill(toSave)).thenReturn(saved);
    when(converter.toDto(saved)).thenReturn(output);

    ResponseEntity<SkillDto> response = controller.create(input);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void update_returns200WithUpdatedDto() {
    SkillDto input = new SkillDto();
    SkillEntity incoming = new SkillEntity();
    SkillEntity updated = new SkillEntity();
    SkillDto output = new SkillDto();
    when(converter.toEntity(input)).thenReturn(incoming);
    when(service.updateSkill(1, incoming)).thenReturn(updated);
    when(converter.toDto(updated)).thenReturn(output);

    ResponseEntity<SkillDto> response = controller.update(1, input);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void delete_returns204AndDelegatesToService() {
    ResponseEntity<Void> response = controller.delete(1);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    verify(service).deleteSkill(1);
  }
}
