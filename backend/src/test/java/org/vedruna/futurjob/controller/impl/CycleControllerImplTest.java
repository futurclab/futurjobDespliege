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
import org.vedruna.futurjob.controller.converter.CycleConverter;
import org.vedruna.futurjob.controller.dto.CycleDto;
import org.vedruna.futurjob.persistance.model.CycleEntity;
import org.vedruna.futurjob.service.CycleService;

@ExtendWith(MockitoExtension.class)
class CycleControllerImplTest {

  @Mock private CycleService service;

  @Mock private CycleConverter converter;

  @InjectMocks private CycleControllerImpl controller;

  @Test
  void getAll_returns200WithDtos() {
    List<CycleEntity> entities = List.of(new CycleEntity());
    List<CycleDto> dtos = List.of(new CycleDto());
    when(service.getAllCycles()).thenReturn(entities);
    when(converter.toDtoList(entities)).thenReturn(dtos);

    ResponseEntity<List<CycleDto>> response = controller.getAll();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(dtos, response.getBody());
  }

  @Test
  void getById_returns200WithDto() {
    CycleEntity entity = new CycleEntity();
    CycleDto dto = new CycleDto();
    when(service.getCycleById(1)).thenReturn(entity);
    when(converter.toDto(entity)).thenReturn(dto);

    ResponseEntity<CycleDto> response = controller.getById(1);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(dto, response.getBody());
  }

  @Test
  void create_returns201WithCreatedDto() {
    CycleDto input = new CycleDto();
    input.setBranchId(5);
    CycleEntity toSave = new CycleEntity();
    CycleEntity saved = new CycleEntity();
    CycleDto output = new CycleDto();
    when(converter.toEntity(input)).thenReturn(toSave);
    when(service.createCycle(toSave, 5)).thenReturn(saved);
    when(converter.toDto(saved)).thenReturn(output);

    ResponseEntity<CycleDto> response = controller.create(input);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void update_returns200WithUpdatedDto() {
    CycleDto input = new CycleDto();
    input.setBranchId(5);
    CycleEntity incoming = new CycleEntity();
    CycleEntity updated = new CycleEntity();
    CycleDto output = new CycleDto();
    when(converter.toEntity(input)).thenReturn(incoming);
    when(service.updateCycle(1, incoming, 5)).thenReturn(updated);
    when(converter.toDto(updated)).thenReturn(output);

    ResponseEntity<CycleDto> response = controller.update(1, input);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void delete_returns204AndDelegatesToService() {
    ResponseEntity<Void> response = controller.delete(1);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    verify(service).deleteCycle(1);
  }
}
