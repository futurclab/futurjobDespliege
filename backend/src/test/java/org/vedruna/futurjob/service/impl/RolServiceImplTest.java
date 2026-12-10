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
import org.vedruna.futurjob.persistance.model.RolEntity;
import org.vedruna.futurjob.persistance.repository.RolRepository;

@ExtendWith(MockitoExtension.class)
class RolServiceImplTest {

  @Mock private RolRepository repository;

  @InjectMocks private RolServiceImpl service;

  @Test
  void getAll_returnsAllEntities() {
    List<RolEntity> expected = List.of(new RolEntity(), new RolEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllRoles());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    RolEntity entity = new RolEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    assertSame(entity, service.getRolById(1));
  }

  @Test
  void getById_throwsWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.getRolById(99));
  }

  @Test
  void create_savesAndReturnsEntity() {
    RolEntity entity = new RolEntity();
    entity.setRolName("Nuevo");
    when(repository.existsByRolName("Nuevo")).thenReturn(false);
    when(repository.save(entity)).thenReturn(entity);

    assertSame(entity, service.createRol(entity));
    verify(repository).save(entity);
  }

  @Test
  void create_throwsWhenNameAlreadyExists() {
    RolEntity entity = new RolEntity();
    entity.setRolName("Repetido");
    when(repository.existsByRolName("Repetido")).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> service.createRol(entity));
    verify(repository, never()).save(any());
  }

  @Test
  void update_copiesFieldsIntoExistingEntityAndSavesIt() {
    RolEntity existing = new RolEntity();
    existing.setRolName("Old");
    RolEntity incoming = new RolEntity();
    incoming.setRolName("New");
    when(repository.findById(1)).thenReturn(Optional.of(existing));
    when(repository.existsByRolNameAndRolIdNot("New", 1)).thenReturn(false);
    when(repository.save(existing)).thenReturn(existing);

    RolEntity result = service.updateRol(1, incoming);

    assertSame(existing, result);
    assertEquals("New", existing.getRolName());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    RolEntity incoming = new RolEntity();
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.updateRol(99, incoming));
    verify(repository, never()).save(any());
  }

  @Test
  void update_throwsWhenNameBelongsToAnotherEntity() {
    RolEntity incoming = new RolEntity();
    incoming.setRolName("Repetido");
    when(repository.findById(1)).thenReturn(Optional.of(new RolEntity()));
    when(repository.existsByRolNameAndRolIdNot("Repetido", 1)).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> service.updateRol(1, incoming));
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesExistingEntity() {
    RolEntity entity = new RolEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    service.deleteRol(1);

    verify(repository).delete(entity);
  }

  @Test
  void delete_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.deleteRol(99));
    verify(repository, never()).delete(any());
  }
}
