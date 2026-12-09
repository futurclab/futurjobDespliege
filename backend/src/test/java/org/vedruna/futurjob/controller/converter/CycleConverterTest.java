package org.vedruna.futurjob.controller.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vedruna.futurjob.controller.dto.CycleDto;
import org.vedruna.futurjob.persistance.model.BranchEntity;
import org.vedruna.futurjob.persistance.model.CycleEntity;

class CycleConverterTest {

  private CycleConverter converter;

  @BeforeEach
  void setUp() {
    converter = new CycleConverterImpl();
  }

  @Test
  void toDto_mapsAllFields() {
    CycleEntity entity = new CycleEntity();
    entity.setCycleId(1);
    entity.setName("DAW");
    BranchEntity branch = new BranchEntity();
    branch.setBranchId(7);
    entity.setBranch(branch);
    CycleDto dto = converter.toDto(entity);

    assertNotNull(dto);
    assertEquals(1, dto.getCycleId());
    assertEquals("DAW", dto.getName());
    assertEquals(7, dto.getBranchId());
  }

  @Test
  void toDto_nullEntity_returnsNull() {
    assertNull(converter.toDto(null));
  }

  @Test
  void toDto_entityWithoutBranch_leavesBranchIdNull() {
    CycleEntity entity = new CycleEntity();
    entity.setCycleId(2);
    entity.setName("ASIR");

    CycleDto dto = converter.toDto(entity);

    assertNotNull(dto);
    assertNull(dto.getBranchId());
  }

  @Test
  void toDtoList_mapsEveryElement() {
    CycleEntity entity = new CycleEntity();
    entity.setCycleId(1);
    entity.setName("DAW");
    BranchEntity branch = new BranchEntity();
    branch.setBranchId(7);
    entity.setBranch(branch);
    List<CycleDto> dtos = converter.toDtoList(List.of(entity));

    assertEquals(1, dtos.size());
    assertEquals(1, dtos.get(0).getCycleId());
  }

  @Test
  void toDtoList_nullList_returnsNull() {
    assertNull(converter.toDtoList(null));
  }

  @Test
  void toEntity_mapsFieldsAndIgnoresId() {
    CycleDto dto = new CycleDto();
    dto.setCycleId(99);
    dto.setName("DAW");
    dto.setBranchId(7);
    CycleEntity entity = converter.toEntity(dto);

    assertNotNull(entity);
    assertNull(entity.getCycleId());
    assertEquals("DAW", entity.getName());
    assertNull(entity.getBranch());
  }

  @Test
  void toEntity_nullDto_returnsNull() {
    assertNull(converter.toEntity(null));
  }
}
