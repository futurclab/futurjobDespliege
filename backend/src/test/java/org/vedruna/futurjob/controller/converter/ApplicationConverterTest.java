package org.vedruna.futurjob.controller.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vedruna.futurjob.controller.dto.ApplicationDto;
import org.vedruna.futurjob.persistance.model.ApplicationEntity;
import org.vedruna.futurjob.persistance.model.OfferEntity;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;

class ApplicationConverterTest {

  private ApplicationConverter converter;

  @BeforeEach
  void setUp() {
    converter = new ApplicationConverterImpl();
  }

  private ApplicationEntity fullEntity() {
    OfferEntity offer = new OfferEntity();
    offer.setOfferId(20);
    StudentProfileEntity student = new StudentProfileEntity();
    student.setStudentProfileId(21);
    ApplicationEntity entity = new ApplicationEntity();
    entity.setApplicationId(10);
    entity.setApplicationDate(LocalDate.of(2026, 2, 1));
    entity.setStatus("PENDIENTE");
    entity.setMessage("Me interesa mucho esta oferta");
    entity.setOffer(offer);
    entity.setStudent(student);
    return entity;
  }

  @Test
  void toDto_mapsAllFieldsAndRelationsToIds() {
    ApplicationDto dto = converter.toDto(fullEntity());

    assertNotNull(dto);
    assertEquals(10, dto.getApplicationId());
    assertEquals(LocalDate.of(2026, 2, 1), dto.getApplicationDate());
    assertEquals("PENDIENTE", dto.getStatus());
    assertEquals("Me interesa mucho esta oferta", dto.getMessage());
    assertEquals(20, dto.getOfferId());
    assertEquals(21, dto.getStudentId());
  }

  @Test
  void toDto_nullEntity_returnsNull() {
    assertNull(converter.toDto(null));
  }

  @Test
  void toDto_entityWithoutRelations_leavesIdsNull() {
    ApplicationEntity entity = new ApplicationEntity();

    ApplicationDto dto = converter.toDto(entity);

    assertNotNull(dto);
    assertNull(dto.getOfferId());
    assertNull(dto.getStudentId());
  }

  @Test
  void toDtoList_mapsEveryElement() {
    List<ApplicationDto> dtos = converter.toDtoList(List.of(fullEntity()));

    assertEquals(1, dtos.size());
    assertEquals(10, dtos.get(0).getApplicationId());
  }

  @Test
  void toDtoList_nullList_returnsNull() {
    assertNull(converter.toDtoList(null));
  }

  @Test
  void toEntity_mapsFieldsAndIgnoresIdAndRelations() {
    ApplicationDto dto = new ApplicationDto();
    dto.setApplicationId(99);
    dto.setApplicationDate(LocalDate.of(2026, 2, 1));
    dto.setStatus("PENDIENTE");
    dto.setMessage("Me interesa mucho esta oferta");
    dto.setOfferId(30);
    dto.setStudentId(31);

    ApplicationEntity entity = converter.toEntity(dto);

    assertNotNull(entity);
    assertNull(entity.getApplicationId());
    assertEquals(LocalDate.of(2026, 2, 1), entity.getApplicationDate());
    assertEquals("PENDIENTE", entity.getStatus());
    assertEquals("Me interesa mucho esta oferta", entity.getMessage());
    assertNull(entity.getOffer());
    assertNull(entity.getStudent());
  }

  @Test
  void toEntity_nullDto_returnsNull() {
    assertNull(converter.toEntity(null));
  }
}
