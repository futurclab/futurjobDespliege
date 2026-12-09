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
import org.vedruna.futurjob.controller.converter.RolConverter;
import org.vedruna.futurjob.controller.dto.RolDto;
import org.vedruna.futurjob.persistance.model.RolEntity;
import org.vedruna.futurjob.service.RolService;

@ExtendWith(MockitoExtension.class)
class RolControllerImplTest {

  @Mock private RolService service;

  @Mock private RolConverter converter;

  @InjectMocks private RolControllerImpl controller;

  @Test
  void getAll_returns200WithDtos() {
    List<RolEntity> entities = List.of(new RolEntity());
    List<RolDto> dtos = List.of(new RolDto());
    when(service.getAllRoles()).thenReturn(entities);
    when(converter.toDtoList(entities)).thenReturn(dtos);

    ResponseEntity<List<RolDto>> response = controller.getAll();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(dtos, response.getBody());
  }

  @Test
  void getById_returns200WithDto() {
    RolEntity entity = new RolEntity();
    RolDto dto = new RolDto();
    when(service.getRolById(1)).thenReturn(entity);
    when(converter.toDto(entity)).thenReturn(dto);

    ResponseEntity<RolDto> response = controller.getById(1);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(dto, response.getBody());
  }

  @Test
  void create_returns201WithCreatedDto() {
    RolDto input = new RolDto();
    RolEntity toSave = new RolEntity();
    RolEntity saved = new RolEntity();
    RolDto output = new RolDto();
    when(converter.toEntity(input)).thenReturn(toSave);
    when(service.createRol(toSave)).thenReturn(saved);
    when(converter.toDto(saved)).thenReturn(output);

    ResponseEntity<RolDto> response = controller.create(input);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void update_returns200WithUpdatedDto() {
    RolDto input = new RolDto();
    RolEntity incoming = new RolEntity();
    RolEntity updated = new RolEntity();
    RolDto output = new RolDto();
    when(converter.toEntity(input)).thenReturn(incoming);
    when(service.updateRol(1, incoming)).thenReturn(updated);
    when(converter.toDto(updated)).thenReturn(output);

    ResponseEntity<RolDto> response = controller.update(1, input);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void delete_returns204AndDelegatesToService() {
    ResponseEntity<Void> response = controller.delete(1);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    verify(service).deleteRol(1);
  }
}
