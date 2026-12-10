package org.vedruna.futurjob.controller.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vedruna.futurjob.controller.dto.CenterDto;
import org.vedruna.futurjob.persistance.model.CenterEntity;

class CenterConverterTest {

  private CenterConverter converter;

  @BeforeEach
  void setUp() {
    converter = new CenterConverterImpl();
  }

  @Test
  void toDto_mapsAllFields() {
    CenterEntity entity = new CenterEntity();
    entity.setCenterId(1);
    entity.setName("Vedruna");
    entity.setCity("Sevilla");
    entity.setContactEmail("info@vedruna.es");
    CenterDto dto = converter.toDto(entity);

    assertNotNull(dto);
    assertEquals(1, dto.getCenterId());
    assertEquals("Vedruna", dto.getName());
    assertEquals("Sevilla", dto.getCity());
    assertEquals("info@vedruna.es", dto.getContactEmail());
  }

  @Test
  void toDto_nullEntity_returnsNull() {
    assertNull(converter.toDto(null));
  }

  @Test
  void toDtoList_mapsEveryElement() {
    CenterEntity entity = new CenterEntity();
    entity.setCenterId(1);
    entity.setName("Vedruna");
    entity.setCity("Sevilla");
    entity.setContactEmail("info@vedruna.es");
    List<CenterDto> dtos = converter.toDtoList(List.of(entity));

    assertEquals(1, dtos.size());
    assertEquals(1, dtos.get(0).getCenterId());
  }

  @Test
  void toDtoList_nullList_returnsNull() {
    assertNull(converter.toDtoList(null));
  }

  @Test
  void toEntity_mapsFieldsAndIgnoresId() {
    CenterDto dto = new CenterDto();
    dto.setCenterId(99);
    dto.setName("Vedruna");
    dto.setCity("Sevilla");
    dto.setContactEmail("info@vedruna.es");
    CenterEntity entity = converter.toEntity(dto);

    assertNotNull(entity);
    assertNull(entity.getCenterId());
    assertEquals("Vedruna", entity.getName());
    assertEquals("Sevilla", entity.getCity());
    assertEquals("info@vedruna.es", entity.getContactEmail());
  }

  @Test
  void toEntity_nullDto_returnsNull() {
    assertNull(converter.toEntity(null));
  }
}
