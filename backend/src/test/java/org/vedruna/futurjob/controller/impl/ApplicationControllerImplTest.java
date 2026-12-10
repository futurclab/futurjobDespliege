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
import org.vedruna.futurjob.controller.converter.ApplicationConverter;
import org.vedruna.futurjob.controller.dto.ApplicationDto;
import org.vedruna.futurjob.persistance.model.ApplicationEntity;
import org.vedruna.futurjob.service.ApplicationService;

@ExtendWith(MockitoExtension.class)
class ApplicationControllerImplTest {

  @Mock private ApplicationService service;

  @Mock private ApplicationConverter converter;

  @InjectMocks private ApplicationControllerImpl controller;

  private ApplicationDto inputDto() {
    ApplicationDto dto = new ApplicationDto();
    dto.setOfferId(1);
    dto.setStudentId(2);
    return dto;
  }

  @Test
  void getAll_returns200WithDtos() {
    List<ApplicationEntity> entities = List.of(new ApplicationEntity());
    List<ApplicationDto> dtos = List.of(new ApplicationDto());
    when(service.getAllApplications()).thenReturn(entities);
    when(converter.toDtoList(entities)).thenReturn(dtos);

    ResponseEntity<List<ApplicationDto>> response = controller.getAll();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(dtos, response.getBody());
  }

  @Test
  void getById_returns200WithDto() {
    ApplicationEntity entity = new ApplicationEntity();
    ApplicationDto dto = new ApplicationDto();
    when(service.getApplicationById(1)).thenReturn(entity);
    when(converter.toDto(entity)).thenReturn(dto);

    ResponseEntity<ApplicationDto> response = controller.getById(1);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(dto, response.getBody());
  }

  @Test
  void create_returns201WithCreatedDto() {
    ApplicationDto input = inputDto();
    ApplicationEntity toSave = new ApplicationEntity();
    ApplicationEntity saved = new ApplicationEntity();
    ApplicationDto output = new ApplicationDto();
    when(converter.toEntity(input)).thenReturn(toSave);
    when(service.createApplication(toSave, 1, 2)).thenReturn(saved);
    when(converter.toDto(saved)).thenReturn(output);

    ResponseEntity<ApplicationDto> response = controller.create(input);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void update_returns200WithUpdatedDto() {
    ApplicationDto input = inputDto();
    ApplicationEntity incoming = new ApplicationEntity();
    ApplicationEntity updated = new ApplicationEntity();
    ApplicationDto output = new ApplicationDto();
    when(converter.toEntity(input)).thenReturn(incoming);
    when(service.updateApplication(10, incoming, 1, 2)).thenReturn(updated);
    when(converter.toDto(updated)).thenReturn(output);

    ResponseEntity<ApplicationDto> response = controller.update(10, input);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void delete_returns204AndDelegatesToService() {
    ResponseEntity<Void> response = controller.delete(1);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    verify(service).deleteApplication(1);
  }
}
