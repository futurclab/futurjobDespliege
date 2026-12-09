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
import org.vedruna.futurjob.controller.converter.CompanyProfileConverter;
import org.vedruna.futurjob.controller.dto.CompanyProfileDto;
import org.vedruna.futurjob.persistance.model.CompanyProfileEntity;
import org.vedruna.futurjob.service.CompanyProfileService;

@ExtendWith(MockitoExtension.class)
class CompanyProfileControllerImplTest {

  @Mock private CompanyProfileService service;

  @Mock private CompanyProfileConverter converter;

  @InjectMocks private CompanyProfileControllerImpl controller;

  @Test
  void getAll_returns200WithDtos() {
    List<CompanyProfileEntity> entities = List.of(new CompanyProfileEntity());
    List<CompanyProfileDto> dtos = List.of(new CompanyProfileDto());
    when(service.getAllCompanyProfiles()).thenReturn(entities);
    when(converter.toDtoList(entities)).thenReturn(dtos);

    ResponseEntity<List<CompanyProfileDto>> response = controller.getAll();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(dtos, response.getBody());
  }

  @Test
  void getById_returns200WithDto() {
    CompanyProfileEntity entity = new CompanyProfileEntity();
    CompanyProfileDto dto = new CompanyProfileDto();
    when(service.getCompanyProfileById(1)).thenReturn(entity);
    when(converter.toDto(entity)).thenReturn(dto);

    ResponseEntity<CompanyProfileDto> response = controller.getById(1);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(dto, response.getBody());
  }

  @Test
  void create_returns201WithCreatedDto() {
    CompanyProfileDto input = new CompanyProfileDto();
    input.setUserId(5);
    CompanyProfileEntity toSave = new CompanyProfileEntity();
    CompanyProfileEntity saved = new CompanyProfileEntity();
    CompanyProfileDto output = new CompanyProfileDto();
    when(converter.toEntity(input)).thenReturn(toSave);
    when(service.createCompanyProfile(toSave, 5)).thenReturn(saved);
    when(converter.toDto(saved)).thenReturn(output);

    ResponseEntity<CompanyProfileDto> response = controller.create(input);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void update_returns200WithUpdatedDto() {
    CompanyProfileDto input = new CompanyProfileDto();
    input.setUserId(5);
    CompanyProfileEntity incoming = new CompanyProfileEntity();
    CompanyProfileEntity updated = new CompanyProfileEntity();
    CompanyProfileDto output = new CompanyProfileDto();
    when(converter.toEntity(input)).thenReturn(incoming);
    when(service.updateCompanyProfile(10, incoming, 5)).thenReturn(updated);
    when(converter.toDto(updated)).thenReturn(output);

    ResponseEntity<CompanyProfileDto> response = controller.update(10, input);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void delete_returns204AndDelegatesToService() {
    ResponseEntity<Void> response = controller.delete(1);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    verify(service).deleteCompanyProfile(1);
  }
}
