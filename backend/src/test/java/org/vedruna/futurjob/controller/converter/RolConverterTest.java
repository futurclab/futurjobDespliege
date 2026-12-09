package org.vedruna.futurjob.controller.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vedruna.futurjob.controller.dto.RolDto;
import org.vedruna.futurjob.persistance.model.RolEntity;

class RolConverterTest {

  private RolConverter converter;

  @BeforeEach
  void setUp() {
    converter = new RolConverterImpl();
  }

  @Test
  void toDto_mapsAllFields() {
    RolEntity entity = new RolEntity();
    entity.setRolId(1);
    entity.setRolName("MODERATOR");
    RolDto dto = converter.toDto(entity);

    assertNotNull(dto);
    assertEquals(1, dto.getRolId());
    assertEquals("MODERATOR", dto.getRolName());
  }

  @Test
  void toDto_nullEntity_returnsNull() {
    assertNull(converter.toDto(null));
  }

  @Test
  void toDtoList_mapsEveryElement() {
    RolEntity entity = new RolEntity();
    entity.setRolId(1);
    entity.setRolName("MODERATOR");
    List<RolDto> dtos = converter.toDtoList(List.of(entity));

    assertEquals(1, dtos.size());
    assertEquals(1, dtos.get(0).getRolId());
  }

  @Test
  void toDtoList_nullList_returnsNull() {
    assertNull(converter.toDtoList(null));
  }

  @Test
  void toEntity_mapsFieldsAndIgnoresId() {
    RolDto dto = new RolDto();
    dto.setRolId(99);
    dto.setRolName("MODERATOR");
    RolEntity entity = converter.toEntity(dto);

    assertNotNull(entity);
    assertNull(entity.getRolId());
    assertEquals("MODERATOR", entity.getRolName());
  }

  @Test
  void toEntity_nullDto_returnsNull() {
    assertNull(converter.toEntity(null));
  }
}
