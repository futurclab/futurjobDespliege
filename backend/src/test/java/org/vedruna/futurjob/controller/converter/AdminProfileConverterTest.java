package org.vedruna.futurjob.controller.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vedruna.futurjob.controller.dto.AdminProfileDto;
import org.vedruna.futurjob.persistance.model.AdminProfileEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;

class AdminProfileConverterTest {

  private AdminProfileConverter converter;

  @BeforeEach
  void setUp() {
    converter = new AdminProfileConverterImpl();
  }

  private AdminProfileEntity fullEntity() {
    UserEntity user = new UserEntity();
    user.setUserId(20);
    AdminProfileEntity entity = new AdminProfileEntity();
    entity.setAdminProfileId(10);
    entity.setName("Laura");
    entity.setSurname("García");
    entity.setUser(user);
    return entity;
  }

  @Test
  void toDto_mapsAllFieldsAndRelationsToIds() {
    AdminProfileDto dto = converter.toDto(fullEntity());

    assertNotNull(dto);
    assertEquals(10, dto.getAdminProfileId());
    assertEquals("Laura", dto.getName());
    assertEquals("García", dto.getSurname());
    assertEquals(20, dto.getUserId());
  }

  @Test
  void toDto_nullEntity_returnsNull() {
    assertNull(converter.toDto(null));
  }

  @Test
  void toDto_entityWithoutRelations_leavesIdsNull() {
    AdminProfileEntity entity = new AdminProfileEntity();

    AdminProfileDto dto = converter.toDto(entity);

    assertNotNull(dto);
    assertNull(dto.getUserId());
  }

  @Test
  void toDtoList_mapsEveryElement() {
    List<AdminProfileDto> dtos = converter.toDtoList(List.of(fullEntity()));

    assertEquals(1, dtos.size());
    assertEquals(10, dtos.get(0).getAdminProfileId());
  }

  @Test
  void toDtoList_nullList_returnsNull() {
    assertNull(converter.toDtoList(null));
  }

  @Test
  void toEntity_mapsFieldsAndIgnoresIdAndRelations() {
    AdminProfileDto dto = new AdminProfileDto();
    dto.setAdminProfileId(99);
    dto.setName("Laura");
    dto.setSurname("García");
    dto.setUserId(30);

    AdminProfileEntity entity = converter.toEntity(dto);

    assertNotNull(entity);
    assertNull(entity.getAdminProfileId());
    assertEquals("Laura", entity.getName());
    assertEquals("García", entity.getSurname());
    assertNull(entity.getUser());
  }

  @Test
  void toEntity_nullDto_returnsNull() {
    assertNull(converter.toEntity(null));
  }
}
