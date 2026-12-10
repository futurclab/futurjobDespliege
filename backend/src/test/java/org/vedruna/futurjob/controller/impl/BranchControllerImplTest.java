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
import org.vedruna.futurjob.controller.converter.BranchConverter;
import org.vedruna.futurjob.controller.dto.BranchDto;
import org.vedruna.futurjob.persistance.model.BranchEntity;
import org.vedruna.futurjob.service.BranchService;

@ExtendWith(MockitoExtension.class)
class BranchControllerImplTest {

  @Mock private BranchService service;

  @Mock private BranchConverter converter;

  @InjectMocks private BranchControllerImpl controller;

  @Test
  void getAll_returns200WithDtos() {
    List<BranchEntity> entities = List.of(new BranchEntity());
    List<BranchDto> dtos = List.of(new BranchDto());
    when(service.getAllBranches()).thenReturn(entities);
    when(converter.toDtoList(entities)).thenReturn(dtos);

    ResponseEntity<List<BranchDto>> response = controller.getAll();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(dtos, response.getBody());
  }

  @Test
  void getById_returns200WithDto() {
    BranchEntity entity = new BranchEntity();
    BranchDto dto = new BranchDto();
    when(service.getBranchById(1)).thenReturn(entity);
    when(converter.toDto(entity)).thenReturn(dto);

    ResponseEntity<BranchDto> response = controller.getById(1);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(dto, response.getBody());
  }

  @Test
  void create_returns201WithCreatedDto() {
    BranchDto input = new BranchDto();
    BranchEntity toSave = new BranchEntity();
    BranchEntity saved = new BranchEntity();
    BranchDto output = new BranchDto();
    when(converter.toEntity(input)).thenReturn(toSave);
    when(service.createBranch(toSave)).thenReturn(saved);
    when(converter.toDto(saved)).thenReturn(output);

    ResponseEntity<BranchDto> response = controller.create(input);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void update_returns200WithUpdatedDto() {
    BranchDto input = new BranchDto();
    BranchEntity incoming = new BranchEntity();
    BranchEntity updated = new BranchEntity();
    BranchDto output = new BranchDto();
    when(converter.toEntity(input)).thenReturn(incoming);
    when(service.updateBranch(1, incoming)).thenReturn(updated);
    when(converter.toDto(updated)).thenReturn(output);

    ResponseEntity<BranchDto> response = controller.update(1, input);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void delete_returns204AndDelegatesToService() {
    ResponseEntity<Void> response = controller.delete(1);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    verify(service).deleteBranch(1);
  }
}
