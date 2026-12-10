package org.vedruna.futurjob.controller.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vedruna.futurjob.controller.dto.BranchDto;
import org.vedruna.futurjob.persistance.model.BranchEntity;

class BranchConverterTest {

  private BranchConverter converter;

  @BeforeEach
  void setUp() {
    converter = new BranchConverterImpl();
  }

  @Test
  void toDto_mapsAllFields() {
    BranchEntity entity = new BranchEntity();
    entity.setBranchId(1);
    entity.setName("Informática");
    BranchDto dto = converter.toDto(entity);

    assertNotNull(dto);
    assertEquals(1, dto.getBranchId());
    assertEquals("Informática", dto.getName());
  }

  @Test
  void toDto_nullEntity_returnsNull() {
    assertNull(converter.toDto(null));
  }

  @Test
  void toDtoList_mapsEveryElement() {
    BranchEntity entity = new BranchEntity();
    entity.setBranchId(1);
    entity.setName("Informática");
    List<BranchDto> dtos = converter.toDtoList(List.of(entity));

    assertEquals(1, dtos.size());
    assertEquals(1, dtos.get(0).getBranchId());
  }

  @Test
  void toDtoList_nullList_returnsNull() {
    assertNull(converter.toDtoList(null));
  }

  @Test
  void toEntity_mapsFieldsAndIgnoresId() {
    BranchDto dto = new BranchDto();
    dto.setBranchId(99);
    dto.setName("Informática");
    BranchEntity entity = converter.toEntity(dto);

    assertNotNull(entity);
    assertNull(entity.getBranchId());
    assertEquals("Informática", entity.getName());
  }

  @Test
  void toEntity_nullDto_returnsNull() {
    assertNull(converter.toEntity(null));
  }
}
