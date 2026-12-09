package org.vedruna.futurjob.controller.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vedruna.futurjob.controller.dto.SkillDto;
import org.vedruna.futurjob.persistance.model.SkillEntity;

class SkillConverterTest {

  private SkillConverter converter;

  @BeforeEach
  void setUp() {
    converter = new SkillConverterImpl();
  }

  @Test
  void toDto_mapsAllFields() {
    SkillEntity entity = new SkillEntity();
    entity.setSkillId(1);
    entity.setName("Trabajo en equipo");
    SkillDto dto = converter.toDto(entity);

    assertNotNull(dto);
    assertEquals(1, dto.getSkillId());
    assertEquals("Trabajo en equipo", dto.getName());
  }

  @Test
  void toDto_nullEntity_returnsNull() {
    assertNull(converter.toDto(null));
  }

  @Test
  void toDtoList_mapsEveryElement() {
    SkillEntity entity = new SkillEntity();
    entity.setSkillId(1);
    entity.setName("Trabajo en equipo");
    List<SkillDto> dtos = converter.toDtoList(List.of(entity));

    assertEquals(1, dtos.size());
    assertEquals(1, dtos.get(0).getSkillId());
  }

  @Test
  void toDtoList_nullList_returnsNull() {
    assertNull(converter.toDtoList(null));
  }

  @Test
  void toEntity_mapsFieldsAndIgnoresId() {
    SkillDto dto = new SkillDto();
    dto.setSkillId(99);
    dto.setName("Trabajo en equipo");
    SkillEntity entity = converter.toEntity(dto);

    assertNotNull(entity);
    assertNull(entity.getSkillId());
    assertEquals("Trabajo en equipo", entity.getName());
  }

  @Test
  void toEntity_nullDto_returnsNull() {
    assertNull(converter.toEntity(null));
  }
}
