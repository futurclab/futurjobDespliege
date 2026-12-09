package org.vedruna.futurjob.controller.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.vedruna.futurjob.controller.converter.StudentProfileConverter;
import org.vedruna.futurjob.controller.dto.StudentProfileDto;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;
import org.vedruna.futurjob.service.StudentProfileService;

@ExtendWith(MockitoExtension.class)
class StudentProfileControllerImplTest {

  @Mock private StudentProfileService service;

  @Mock private StudentProfileConverter converter;

  @InjectMocks private StudentProfileControllerImpl controller;

  private StudentProfileDto inputDto() {
    StudentProfileDto dto = new StudentProfileDto();
    dto.setUserId(1);
    dto.setCycleId(2);
    dto.setCenterId(3);
    dto.setSkillIds(Set.of(4));
    return dto;
  }

  @Test
  void getAll_returns200WithDtos() {
    List<StudentProfileEntity> entities = List.of(new StudentProfileEntity());
    List<StudentProfileDto> dtos = List.of(new StudentProfileDto());
    when(service.getAllStudentProfiles()).thenReturn(entities);
    when(converter.toDtoList(entities)).thenReturn(dtos);

    ResponseEntity<List<StudentProfileDto>> response = controller.getAll();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(dtos, response.getBody());
  }

  @Test
  void getById_returns200WithDto() {
    StudentProfileEntity entity = new StudentProfileEntity();
    StudentProfileDto dto = new StudentProfileDto();
    when(service.getStudentProfileById(1)).thenReturn(entity);
    when(converter.toDto(entity)).thenReturn(dto);

    ResponseEntity<StudentProfileDto> response = controller.getById(1);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(dto, response.getBody());
  }

  @Test
  void create_returns201WithCreatedDto() {
    StudentProfileDto input = inputDto();
    StudentProfileEntity toSave = new StudentProfileEntity();
    StudentProfileEntity saved = new StudentProfileEntity();
    StudentProfileDto output = new StudentProfileDto();
    when(converter.toEntity(input)).thenReturn(toSave);
    when(service.createStudentProfile(toSave, 1, 2, 3, Set.of(4))).thenReturn(saved);
    when(converter.toDto(saved)).thenReturn(output);

    ResponseEntity<StudentProfileDto> response = controller.create(input);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void update_returns200WithUpdatedDto() {
    StudentProfileDto input = inputDto();
    StudentProfileEntity incoming = new StudentProfileEntity();
    StudentProfileEntity updated = new StudentProfileEntity();
    StudentProfileDto output = new StudentProfileDto();
    when(converter.toEntity(input)).thenReturn(incoming);
    when(service.updateStudentProfile(10, incoming, 1, 2, 3, Set.of(4))).thenReturn(updated);
    when(converter.toDto(updated)).thenReturn(output);

    ResponseEntity<StudentProfileDto> response = controller.update(10, input);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void delete_returns204AndDelegatesToService() {
    ResponseEntity<Void> response = controller.delete(1);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    verify(service).deleteStudentProfile(1);
  }
}
