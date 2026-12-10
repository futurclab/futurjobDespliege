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
import org.vedruna.futurjob.controller.converter.CenterConverter;
import org.vedruna.futurjob.controller.dto.CenterDto;
import org.vedruna.futurjob.persistance.model.CenterEntity;
import org.vedruna.futurjob.service.CenterService;

@ExtendWith(MockitoExtension.class)
class CenterControllerImplTest {

  @Mock private CenterService service;

  @Mock private CenterConverter converter;

  @InjectMocks private CenterControllerImpl controller;

  @Test
  void getAll_returns200WithDtos() {
    List<CenterEntity> entities = List.of(new CenterEntity());
    List<CenterDto> dtos = List.of(new CenterDto());
    when(service.getAllCenters()).thenReturn(entities);
    when(converter.toDtoList(entities)).thenReturn(dtos);

    ResponseEntity<List<CenterDto>> response = controller.getAll();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(dtos, response.getBody());
  }

  @Test
  void getById_returns200WithDto() {
    CenterEntity entity = new CenterEntity();
    CenterDto dto = new CenterDto();
    when(service.getCenterById(1)).thenReturn(entity);
    when(converter.toDto(entity)).thenReturn(dto);

    ResponseEntity<CenterDto> response = controller.getById(1);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(dto, response.getBody());
  }

  @Test
  void create_returns201WithCreatedDto() {
    CenterDto input = new CenterDto();
    CenterEntity toSave = new CenterEntity();
    CenterEntity saved = new CenterEntity();
    CenterDto output = new CenterDto();
    when(converter.toEntity(input)).thenReturn(toSave);
    when(service.createCenter(toSave)).thenReturn(saved);
    when(converter.toDto(saved)).thenReturn(output);

    ResponseEntity<CenterDto> response = controller.create(input);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void update_returns200WithUpdatedDto() {
    CenterDto input = new CenterDto();
    CenterEntity incoming = new CenterEntity();
    CenterEntity updated = new CenterEntity();
    CenterDto output = new CenterDto();
    when(converter.toEntity(input)).thenReturn(incoming);
    when(service.updateCenter(1, incoming)).thenReturn(updated);
    when(converter.toDto(updated)).thenReturn(output);

    ResponseEntity<CenterDto> response = controller.update(1, input);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void delete_returns204AndDelegatesToService() {
    ResponseEntity<Void> response = controller.delete(1);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    verify(service).deleteCenter(1);
  }
}
