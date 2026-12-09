package org.vedruna.futurjob.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.SkillEntity;
import org.vedruna.futurjob.persistance.repository.SkillRepository;

@ExtendWith(MockitoExtension.class)
class SkillServiceImplTest {

  @Mock private SkillRepository repository;

  @InjectMocks private SkillServiceImpl service;

  @Test
  void getAll_returnsAllEntities() {
    List<SkillEntity> expected = List.of(new SkillEntity(), new SkillEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllSkills());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    SkillEntity entity = new SkillEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    assertSame(entity, service.getSkillById(1));
  }

  @Test
  void getById_throwsWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.getSkillById(99));
  }

  @Test
  void create_savesAndReturnsEntity() {
    SkillEntity entity = new SkillEntity();
    entity.setName("Nuevo");
    when(repository.existsByName("Nuevo")).thenReturn(false);
    when(repository.save(entity)).thenReturn(entity);

    assertSame(entity, service.createSkill(entity));
    verify(repository).save(entity);
  }

  @Test
  void create_throwsWhenNameAlreadyExists() {
    SkillEntity entity = new SkillEntity();
    entity.setName("Repetido");
    when(repository.existsByName("Repetido")).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> service.createSkill(entity));
    verify(repository, never()).save(any());
  }

  @Test
  void update_copiesFieldsIntoExistingEntityAndSavesIt() {
    SkillEntity existing = new SkillEntity();
    existing.setName("Old");
    SkillEntity incoming = new SkillEntity();
    incoming.setName("New");
    when(repository.findById(1)).thenReturn(Optional.of(existing));
    when(repository.existsByNameAndSkillIdNot("New", 1)).thenReturn(false);
    when(repository.save(existing)).thenReturn(existing);

    SkillEntity result = service.updateSkill(1, incoming);

    assertSame(existing, result);
    assertEquals("New", existing.getName());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    SkillEntity incoming = new SkillEntity();
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.updateSkill(99, incoming));
    verify(repository, never()).save(any());
  }

  @Test
  void update_throwsWhenNameBelongsToAnotherEntity() {
    SkillEntity incoming = new SkillEntity();
    incoming.setName("Repetido");
    when(repository.findById(1)).thenReturn(Optional.of(new SkillEntity()));
    when(repository.existsByNameAndSkillIdNot("Repetido", 1)).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> service.updateSkill(1, incoming));
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesExistingEntity() {
    SkillEntity entity = new SkillEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    service.deleteSkill(1);

    verify(repository).delete(entity);
  }

  @Test
  void delete_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.deleteSkill(99));
    verify(repository, never()).delete(any());
  }
}
