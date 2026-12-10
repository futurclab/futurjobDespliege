package org.vedruna.futurjob.controller.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vedruna.futurjob.controller.dto.OfferDto;
import org.vedruna.futurjob.persistance.model.BranchEntity;
import org.vedruna.futurjob.persistance.model.CompanyProfileEntity;
import org.vedruna.futurjob.persistance.model.OfferEntity;

class OfferConverterTest {

  private OfferConverter converter;

  @BeforeEach
  void setUp() {
    converter = new OfferConverterImpl();
  }

  private OfferEntity fullEntity() {
    BranchEntity branch = new BranchEntity();
    branch.setBranchId(20);
    CompanyProfileEntity company = new CompanyProfileEntity();
    company.setCompanyProfileId(21);
    OfferEntity entity = new OfferEntity();
    entity.setOfferId(10);
    entity.setTitle("Prácticas de desarrollo web");
    entity.setDescription("Prácticas en una empresa de software");
    entity.setTasks("Desarrollo de APIs REST");
    entity.setRequirements("Conocimientos de Java y Spring");
    entity.setCity("Sevilla");
    entity.setPaid(true);
    entity.setPublicationDate(LocalDate.of(2026, 1, 15));
    entity.setSchedule("Mañanas");
    entity.setStatus("ABIERTA");
    entity.setModerationStatus("APROBADA");
    entity.setSalary(new BigDecimal("500.00"));
    entity.setBranch(branch);
    entity.setCompany(company);
    return entity;
  }

  @Test
  void toDto_mapsAllFieldsAndRelationsToIds() {
    OfferDto dto = converter.toDto(fullEntity());

    assertNotNull(dto);
    assertEquals(10, dto.getOfferId());
    assertEquals("Prácticas de desarrollo web", dto.getTitle());
    assertEquals("Prácticas en una empresa de software", dto.getDescription());
    assertEquals("Desarrollo de APIs REST", dto.getTasks());
    assertEquals("Conocimientos de Java y Spring", dto.getRequirements());
    assertEquals("Sevilla", dto.getCity());
    assertEquals(true, dto.getPaid());
    assertEquals(LocalDate.of(2026, 1, 15), dto.getPublicationDate());
    assertEquals("Mañanas", dto.getSchedule());
    assertEquals("ABIERTA", dto.getStatus());
    assertEquals("APROBADA", dto.getModerationStatus());
    assertEquals(new BigDecimal("500.00"), dto.getSalary());
    assertEquals(20, dto.getBranchId());
    assertEquals(21, dto.getCompanyId());
  }

  @Test
  void toDto_nullEntity_returnsNull() {
    assertNull(converter.toDto(null));
  }

  @Test
  void toDto_entityWithoutRelations_leavesIdsNull() {
    OfferEntity entity = new OfferEntity();

    OfferDto dto = converter.toDto(entity);

    assertNotNull(dto);
    assertNull(dto.getBranchId());
    assertNull(dto.getCompanyId());
  }

  @Test
  void toDtoList_mapsEveryElement() {
    List<OfferDto> dtos = converter.toDtoList(List.of(fullEntity()));

    assertEquals(1, dtos.size());
    assertEquals(10, dtos.get(0).getOfferId());
  }

  @Test
  void toDtoList_nullList_returnsNull() {
    assertNull(converter.toDtoList(null));
  }

  @Test
  void toEntity_mapsFieldsAndIgnoresIdAndRelations() {
    OfferDto dto = new OfferDto();
    dto.setOfferId(99);
    dto.setTitle("Prácticas de desarrollo web");
    dto.setDescription("Prácticas en una empresa de software");
    dto.setTasks("Desarrollo de APIs REST");
    dto.setRequirements("Conocimientos de Java y Spring");
    dto.setCity("Sevilla");
    dto.setPaid(true);
    dto.setPublicationDate(LocalDate.of(2026, 1, 15));
    dto.setSchedule("Mañanas");
    dto.setStatus("ABIERTA");
    dto.setModerationStatus("APROBADA");
    dto.setSalary(new BigDecimal("500.00"));
    dto.setBranchId(30);
    dto.setCompanyId(31);

    OfferEntity entity = converter.toEntity(dto);

    assertNotNull(entity);
    assertNull(entity.getOfferId());
    assertEquals("Prácticas de desarrollo web", entity.getTitle());
    assertEquals("Prácticas en una empresa de software", entity.getDescription());
    assertEquals("Desarrollo de APIs REST", entity.getTasks());
    assertEquals("Conocimientos de Java y Spring", entity.getRequirements());
    assertEquals("Sevilla", entity.getCity());
    assertEquals(true, entity.getPaid());
    assertEquals(LocalDate.of(2026, 1, 15), entity.getPublicationDate());
    assertEquals("Mañanas", entity.getSchedule());
    assertEquals("ABIERTA", entity.getStatus());
    assertEquals("APROBADA", entity.getModerationStatus());
    assertEquals(new BigDecimal("500.00"), entity.getSalary());
    assertNull(entity.getBranch());
    assertNull(entity.getCompany());
  }

  @Test
  void toEntity_nullDto_returnsNull() {
    assertNull(converter.toEntity(null));
  }
}
