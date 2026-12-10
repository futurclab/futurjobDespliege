package org.vedruna.futurjob.controller.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vedruna.futurjob.controller.dto.CompanyProfileDto;
import org.vedruna.futurjob.persistance.model.CompanyProfileEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;

class CompanyProfileConverterTest {

  private CompanyProfileConverter converter;

  @BeforeEach
  void setUp() {
    converter = new CompanyProfileConverterImpl();
  }

  private CompanyProfileEntity fullEntity() {
    UserEntity user = new UserEntity();
    user.setUserId(7);

    CompanyProfileEntity entity = new CompanyProfileEntity();
    entity.setCompanyProfileId(10);
    entity.setName("Acme");
    entity.setSector("Tecnología");
    entity.setWebsite("https://acme.com");
    entity.setCity("Sevilla");
    entity.setDescription("Empresa de software");
    entity.setCif("A12345678");
    entity.setPhone("600000000");
    entity.setAddress("Calle Sol 1");
    entity.setUser(user);
    return entity;
  }

  @Test
  void toDto_mapsAllFieldsAndUserToId() {
    CompanyProfileDto dto = converter.toDto(fullEntity());

    assertNotNull(dto);
    assertEquals(10, dto.getCompanyProfileId());
    assertEquals("Acme", dto.getName());
    assertEquals("Tecnología", dto.getSector());
    assertEquals("https://acme.com", dto.getWebsite());
    assertEquals("Sevilla", dto.getCity());
    assertEquals("Empresa de software", dto.getDescription());
    assertEquals("A12345678", dto.getCif());
    assertEquals("600000000", dto.getPhone());
    assertEquals("Calle Sol 1", dto.getAddress());
    assertEquals(7, dto.getUserId());
  }

  @Test
  void toDto_nullEntity_returnsNull() {
    assertNull(converter.toDto(null));
  }

  @Test
  void toDto_entityWithoutUser_leavesUserIdNull() {
    CompanyProfileEntity entity = new CompanyProfileEntity();
    entity.setName("Acme");

    CompanyProfileDto dto = converter.toDto(entity);

    assertNotNull(dto);
    assertNull(dto.getUserId());
  }

  @Test
  void toDtoList_mapsEveryElement() {
    List<CompanyProfileDto> dtos = converter.toDtoList(List.of(fullEntity()));

    assertEquals(1, dtos.size());
    assertEquals(10, dtos.get(0).getCompanyProfileId());
  }

  @Test
  void toDtoList_nullList_returnsNull() {
    assertNull(converter.toDtoList(null));
  }

  @Test
  void toEntity_mapsFieldsAndIgnoresIdAndUser() {
    CompanyProfileDto dto = new CompanyProfileDto();
    dto.setCompanyProfileId(99);
    dto.setName("Acme");
    dto.setSector("Tecnología");
    dto.setWebsite("https://acme.com");
    dto.setCity("Sevilla");
    dto.setDescription("Empresa de software");
    dto.setCif("A12345678");
    dto.setPhone("600000000");
    dto.setAddress("Calle Sol 1");
    dto.setUserId(7);

    CompanyProfileEntity entity = converter.toEntity(dto);

    assertNotNull(entity);
    assertNull(entity.getCompanyProfileId());
    assertEquals("Acme", entity.getName());
    assertEquals("Tecnología", entity.getSector());
    assertEquals("https://acme.com", entity.getWebsite());
    assertEquals("Sevilla", entity.getCity());
    assertEquals("Empresa de software", entity.getDescription());
    assertEquals("A12345678", entity.getCif());
    assertEquals("600000000", entity.getPhone());
    assertEquals("Calle Sol 1", entity.getAddress());
    assertNull(entity.getUser());
  }

  @Test
  void toEntity_nullDto_returnsNull() {
    assertNull(converter.toEntity(null));
  }
}
