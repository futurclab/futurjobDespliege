package org.vedruna.futurjob.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.CenterEntity;
import org.vedruna.futurjob.persistance.model.CycleEntity;
import org.vedruna.futurjob.persistance.model.SkillEntity;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.persistance.repository.CenterRepository;
import org.vedruna.futurjob.persistance.repository.CycleRepository;
import org.vedruna.futurjob.persistance.repository.SkillRepository;
import org.vedruna.futurjob.persistance.repository.StudentProfileRepository;
import org.vedruna.futurjob.persistance.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class StudentProfileServiceImplTest {

  @Mock private StudentProfileRepository repository;

  @Mock private UserRepository userRepository;

  @Mock private CycleRepository cycleRepository;

  @Mock private CenterRepository centerRepository;

  @Mock private SkillRepository skillRepository;

  @InjectMocks private StudentProfileServiceImpl service;

  private void stubUserCycleCenter() {
    when(userRepository.findById(1)).thenReturn(Optional.of(new UserEntity()));
    when(cycleRepository.findById(2)).thenReturn(Optional.of(new CycleEntity()));
    when(centerRepository.findById(3)).thenReturn(Optional.of(new CenterEntity()));
  }

  @Test
  void getAll_returnsAllEntities() {
    List<StudentProfileEntity> expected = List.of(new StudentProfileEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllStudentProfiles());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    StudentProfileEntity entity = new StudentProfileEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    assertSame(entity, service.getStudentProfileById(1));
  }

  @Test
  void getById_throwsWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.getStudentProfileById(99));
  }

  @Test
  void create_assignsRelationsAndSkillsAndSaves() {
    StudentProfileEntity profile = new StudentProfileEntity();
    stubUserCycleCenter();
    when(skillRepository.findAllById(Set.of(4, 5)))
        .thenReturn(List.of(new SkillEntity(), new SkillEntity()));
    when(repository.save(profile)).thenReturn(profile);

    StudentProfileEntity result = service.createStudentProfile(profile, 1, 2, 3, Set.of(4, 5));

    assertSame(profile, result);
    assertTrue(profile.getUser() != null);
    assertTrue(profile.getCycle() != null);
    assertTrue(profile.getCenter() != null);
    assertEquals(2, profile.getSkills().size());
    verify(repository).save(profile);
  }

  @Test
  void create_withoutSkills_leavesSkillsEmpty() {
    StudentProfileEntity profile = new StudentProfileEntity();
    stubUserCycleCenter();
    when(repository.save(profile)).thenReturn(profile);

    service.createStudentProfile(profile, 1, 2, 3, null);

    assertTrue(profile.getSkills().isEmpty());
    verify(skillRepository, never()).findAllById(any());
  }

  @Test
  void create_throwsWhenUserAlreadyHasProfile() {
    StudentProfileEntity existing = new StudentProfileEntity();
    existing.setStudentProfileId(10);
    when(repository.findByUserUserId(1)).thenReturn(Optional.of(existing));

    assertThrows(
        DuplicateResourceException.class,
        () -> service.createStudentProfile(new StudentProfileEntity(), 1, 2, 3, null));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenUserDoesNotExist() {
    when(userRepository.findById(1)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> service.createStudentProfile(new StudentProfileEntity(), 1, 2, 3, null));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenCycleDoesNotExist() {
    when(userRepository.findById(1)).thenReturn(Optional.of(new UserEntity()));
    when(cycleRepository.findById(2)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> service.createStudentProfile(new StudentProfileEntity(), 1, 2, 3, null));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenCenterDoesNotExist() {
    when(userRepository.findById(1)).thenReturn(Optional.of(new UserEntity()));
    when(cycleRepository.findById(2)).thenReturn(Optional.of(new CycleEntity()));
    when(centerRepository.findById(3)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> service.createStudentProfile(new StudentProfileEntity(), 1, 2, 3, null));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenSomeSkillDoesNotExist() {
    stubUserCycleCenter();
    when(skillRepository.findAllById(Set.of(4, 5))).thenReturn(List.of(new SkillEntity()));

    assertThrows(
        ResourceNotFoundException.class,
        () -> service.createStudentProfile(new StudentProfileEntity(), 1, 2, 3, Set.of(4, 5)));
    verify(repository, never()).save(any());
  }

  @Test
  void update_copiesFieldsAndRelationsIntoExistingEntity() {
    StudentProfileEntity existing = new StudentProfileEntity();
    existing.setStudentProfileId(10);
    existing.setName("Old");
    StudentProfileEntity incoming = new StudentProfileEntity();
    incoming.setName("New");
    incoming.setSurname("Surname");
    incoming.setCvFile("cv.pdf");
    incoming.setCity("Sevilla");
    incoming.setAvailability("Mañanas");
    incoming.setPresentation("Hola");
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    when(repository.findByUserUserId(1)).thenReturn(Optional.of(existing));
    stubUserCycleCenter();
    when(repository.save(existing)).thenReturn(existing);

    StudentProfileEntity result = service.updateStudentProfile(10, incoming, 1, 2, 3, null);

    assertSame(existing, result);
    assertEquals("New", existing.getName());
    assertEquals("Surname", existing.getSurname());
    assertEquals("cv.pdf", existing.getCvFile());
    assertEquals("Sevilla", existing.getCity());
    assertEquals("Mañanas", existing.getAvailability());
    assertEquals("Hola", existing.getPresentation());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> service.updateStudentProfile(99, new StudentProfileEntity(), 1, 2, 3, null));
    verify(repository, never()).save(any());
  }

  @Test
  void update_throwsWhenUserBelongsToAnotherProfile() {
    StudentProfileEntity existing = new StudentProfileEntity();
    existing.setStudentProfileId(10);
    StudentProfileEntity other = new StudentProfileEntity();
    other.setStudentProfileId(99);
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    when(repository.findByUserUserId(1)).thenReturn(Optional.of(other));

    assertThrows(
        DuplicateResourceException.class,
        () -> service.updateStudentProfile(10, new StudentProfileEntity(), 1, 2, 3, null));
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesExistingEntity() {
    StudentProfileEntity entity = new StudentProfileEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    service.deleteStudentProfile(1);

    verify(repository).delete(entity);
  }

  @Test
  void delete_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.deleteStudentProfile(99));
    verify(repository, never()).delete(any());
  }
}
