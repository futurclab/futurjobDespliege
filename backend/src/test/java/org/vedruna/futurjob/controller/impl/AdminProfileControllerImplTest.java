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
import org.vedruna.futurjob.controller.converter.AdminProfileConverter;
import org.vedruna.futurjob.controller.dto.AdminProfileDto;
import org.vedruna.futurjob.persistance.model.AdminProfileEntity;
import org.vedruna.futurjob.service.AdminProfileService;

@ExtendWith(MockitoExtension.class)
class AdminProfileControllerImplTest {

  @Mock private AdminProfileService service;

  @Mock private AdminProfileConverter converter;

  @InjectMocks private AdminProfileControllerImpl controller;

  private AdminProfileDto inputDto() {
    AdminProfileDto dto = new AdminProfileDto();
    dto.setUserId(1);
    return dto;
  }

  @Test
  void getAll_returns200WithDtos() {
    List<AdminProfileEntity> entities = List.of(new AdminProfileEntity());
    List<AdminProfileDto> dtos = List.of(new AdminProfileDto());
    when(service.getAllAdminProfiles()).thenReturn(entities);
    when(converter.toDtoList(entities)).thenReturn(dtos);

    ResponseEntity<List<AdminProfileDto>> response = controller.getAll();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(dtos, response.getBody());
  }

  @Test
  void getById_returns200WithDto() {
    AdminProfileEntity entity = new AdminProfileEntity();
    AdminProfileDto dto = new AdminProfileDto();
    when(service.getAdminProfileById(1)).thenReturn(entity);
    when(converter.toDto(entity)).thenReturn(dto);

    ResponseEntity<AdminProfileDto> response = controller.getById(1);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(dto, response.getBody());
  }

  @Test
  void create_returns201WithCreatedDto() {
    AdminProfileDto input = inputDto();
    AdminProfileEntity toSave = new AdminProfileEntity();
    AdminProfileEntity saved = new AdminProfileEntity();
    AdminProfileDto output = new AdminProfileDto();
    when(converter.toEntity(input)).thenReturn(toSave);
    when(service.createAdminProfile(toSave, 1)).thenReturn(saved);
    when(converter.toDto(saved)).thenReturn(output);

    ResponseEntity<AdminProfileDto> response = controller.create(input);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void update_returns200WithUpdatedDto() {
    AdminProfileDto input = inputDto();
    AdminProfileEntity incoming = new AdminProfileEntity();
    AdminProfileEntity updated = new AdminProfileEntity();
    AdminProfileDto output = new AdminProfileDto();
    when(converter.toEntity(input)).thenReturn(incoming);
    when(service.updateAdminProfile(10, incoming, 1)).thenReturn(updated);
    when(converter.toDto(updated)).thenReturn(output);

    ResponseEntity<AdminProfileDto> response = controller.update(10, input);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void delete_returns204AndDelegatesToService() {
    ResponseEntity<Void> response = controller.delete(1);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    verify(service).deleteAdminProfile(1);
  }
}
