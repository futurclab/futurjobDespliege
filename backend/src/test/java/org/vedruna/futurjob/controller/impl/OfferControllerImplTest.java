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
import org.vedruna.futurjob.controller.converter.OfferConverter;
import org.vedruna.futurjob.controller.dto.OfferDto;
import org.vedruna.futurjob.persistance.model.OfferEntity;
import org.vedruna.futurjob.service.OfferService;

@ExtendWith(MockitoExtension.class)
class OfferControllerImplTest {

  @Mock private OfferService service;

  @Mock private OfferConverter converter;

  @InjectMocks private OfferControllerImpl controller;

  private OfferDto inputDto() {
    OfferDto dto = new OfferDto();
    dto.setBranchId(1);
    dto.setCompanyId(1);
    return dto;
  }

  @Test
  void getAll_returns200WithDtos() {
    List<OfferEntity> entities = List.of(new OfferEntity());
    List<OfferDto> dtos = List.of(new OfferDto());
    when(service.getAllOffers()).thenReturn(entities);
    when(converter.toDtoList(entities)).thenReturn(dtos);

    ResponseEntity<List<OfferDto>> response = controller.getAll();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(dtos, response.getBody());
  }

  @Test
  void getById_returns200WithDto() {
    OfferEntity entity = new OfferEntity();
    OfferDto dto = new OfferDto();
    when(service.getOfferById(1)).thenReturn(entity);
    when(converter.toDto(entity)).thenReturn(dto);

    ResponseEntity<OfferDto> response = controller.getById(1);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(dto, response.getBody());
  }

  @Test
  void create_returns201WithCreatedDto() {
    OfferDto input = inputDto();
    OfferEntity toSave = new OfferEntity();
    OfferEntity saved = new OfferEntity();
    OfferDto output = new OfferDto();
    when(converter.toEntity(input)).thenReturn(toSave);
    when(service.createOffer(toSave, 1, 1)).thenReturn(saved);
    when(converter.toDto(saved)).thenReturn(output);

    ResponseEntity<OfferDto> response = controller.create(input);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void update_returns200WithUpdatedDto() {
    OfferDto input = inputDto();
    OfferEntity incoming = new OfferEntity();
    OfferEntity updated = new OfferEntity();
    OfferDto output = new OfferDto();
    when(converter.toEntity(input)).thenReturn(incoming);
    when(service.updateOffer(10, incoming, 1, 1)).thenReturn(updated);
    when(converter.toDto(updated)).thenReturn(output);

    ResponseEntity<OfferDto> response = controller.update(10, input);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(output, response.getBody());
  }

  @Test
  void delete_returns204AndDelegatesToService() {
    ResponseEntity<Void> response = controller.delete(1);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    verify(service).deleteOffer(1);
  }
}
