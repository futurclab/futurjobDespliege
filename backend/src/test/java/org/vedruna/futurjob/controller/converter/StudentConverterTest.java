package org.vedruna.futurjob.controller.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vedruna.futurjob.controller.dto.StudentProfileDto;
import org.vedruna.futurjob.persistance.model.CenterEntity;
import org.vedruna.futurjob.persistance.model.CycleEntity;
import org.vedruna.futurjob.persistance.model.SkillEntity;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;

class StudentProfileConverterTest {

  private StudentProfileConverter converter;

  @BeforeEach
  void setUp() {
    converter = new StudentProfileConverterImpl();
  }

  private StudentProfileEntity fullEntity() {
    UserEntity user = new UserEntity();
    user.setUserId(1);
    CycleEntity cycle = new CycleEntity();
    cycle.setCycleId(2);
    CenterEntity center = new CenterEntity();
    center.setCenterId(3);
    SkillEntity skill = new SkillEntity();
    skill.setSkillId(4);

    StudentProfileEntity entity = new StudentProfileEntity();
    entity.setStudentProfileId(10);
    entity.setName("Ana");
    entity.setSurname("Pérez");
    entity.setCvFile("cv.pdf");
    entity.setCity("Sevilla");
    entity.setAvailability("Mañanas");
    entity.setPresentation("Hola");
    entity.setUser(user);
    entity.setCycle(cycle);
    entity.setCenter(center);
    entity.setSkills(new HashSet<>(Set.of(skill)));
    return entity;
  }

  @Test
  void toDto_mapsAllFieldsAndRelationsToIds() {
    StudentProfileDto dto = converter.toDto(fullEntity());

    assertNotNull(dto);
    assertEquals(10, dto.getStudentProfileId());
    assertEquals("Ana", dto.getName());
    assertEquals("Pérez", dto.getSurname());
    assertEquals("cv.pdf", dto.getCvFile());
    assertEquals("Sevilla", dto.getCity());
    assertEquals("Mañanas", dto.getAvailability());
    assertEquals("Hola", dto.getPresentation());
    assertEquals(1, dto.getUserId());
    assertEquals(2, dto.getCycleId());
    assertEquals(3, dto.getCenterId());
    assertEquals(Set.of(4), dto.getSkillIds());
  }

  @Test
  void toDto_nullEntity_returnsNull() {
    assertNull(converter.toDto(null));
  }

  @Test
  void toDto_entityWithoutRelations_leavesIdsNull() {
    StudentProfileEntity entity = new StudentProfileEntity();
    entity.setName("Ana");
    entity.setSkills(null);

    StudentProfileDto dto = converter.toDto(entity);

    assertNotNull(dto);
    assertNull(dto.getUserId());
    assertNull(dto.getCycleId());
    assertNull(dto.getCenterId());
  }

  @Test
  void toDto_skillListWithNullElement_mapsNullId() {
    StudentProfileEntity entity = fullEntity();
    Set<SkillEntity> skills = new HashSet<>();
    skills.add(null);
    entity.setSkills(skills);

    StudentProfileDto dto = converter.toDto(entity);

    assertEquals(1, dto.getSkillIds().size());
    assertTrue(dto.getSkillIds().contains(null));
  }

  @Test
  void toDtoList_mapsEveryElement() {
    List<StudentProfileDto> dtos = converter.toDtoList(List.of(fullEntity()));

    assertEquals(1, dtos.size());
    assertEquals(10, dtos.get(0).getStudentProfileId());
  }

  @Test
  void toDtoList_nullList_returnsNull() {
    assertNull(converter.toDtoList(null));
  }

  @Test
  void toEntity_mapsFieldsAndIgnoresIdAndRelations() {
    StudentProfileDto dto = new StudentProfileDto();
    dto.setStudentProfileId(99);
    dto.setName("Ana");
    dto.setSurname("Pérez");
    dto.setCvFile("cv.pdf");
    dto.setCity("Sevilla");
    dto.setAvailability("Mañanas");
    dto.setPresentation("Hola");
    dto.setUserId(1);
    dto.setCycleId(2);
    dto.setCenterId(3);

    StudentProfileEntity entity = converter.toEntity(dto);

    assertNotNull(entity);
    assertNull(entity.getStudentProfileId());
    assertEquals("Ana", entity.getName());
    assertEquals("Pérez", entity.getSurname());
    assertEquals("cv.pdf", entity.getCvFile());
    assertEquals("Sevilla", entity.getCity());
    assertEquals("Mañanas", entity.getAvailability());
    assertEquals("Hola", entity.getPresentation());
    assertNull(entity.getUser());
    assertNull(entity.getCycle());
    assertNull(entity.getCenter());
  }

  @Test
  void toEntity_nullDto_returnsNull() {
    assertNull(converter.toEntity(null));
  }
}
