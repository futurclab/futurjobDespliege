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
import org.vedruna.futurjob.persistance.model.CenterEntity;
import org.vedruna.futurjob.persistance.repository.CenterRepository;

@ExtendWith(MockitoExtension.class)
class CenterServiceImplTest {

  @Mock private CenterRepository repository;

  @InjectMocks private CenterServiceImpl service;

  @Test
  void getAll_returnsAllEntities() {
    List<CenterEntity> expected = List.of(new CenterEntity(), new CenterEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllCenters());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    CenterEntity entity = new CenterEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    assertSame(entity, service.getCenterById(1));
  }

  @Test
  void getById_throwsWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.getCenterById(99));
  }

  @Test
  void create_savesAndReturnsEntity() {
    CenterEntity entity = new CenterEntity();
    entity.setName("Vedruna");
    when(repository.existsByName("Vedruna")).thenReturn(false);
    when(repository.save(entity)).thenReturn(entity);

    assertSame(entity, service.createCenter(entity));
    verify(repository).save(entity);
  }

  @Test
  void create_throwsWhenNameAlreadyExists() {
    CenterEntity entity = new CenterEntity();
    entity.setName("Vedruna");
    when(repository.existsByName("Vedruna")).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> service.createCenter(entity));
    verify(repository, never()).save(any());
  }

  @Test
  void update_copiesFieldsIntoExistingEntityAndSavesIt() {
    CenterEntity existing = new CenterEntity();
    existing.setName("Old");
    CenterEntity incoming = new CenterEntity();
    incoming.setName("New");
    when(repository.findById(1)).thenReturn(Optional.of(existing));
    when(repository.existsByNameAndCenterIdNot("New", 1)).thenReturn(false);
    when(repository.save(existing)).thenReturn(existing);

    CenterEntity result = service.updateCenter(1, incoming);

    assertSame(existing, result);
    assertEquals("New", existing.getName());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    CenterEntity incoming = new CenterEntity();
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.updateCenter(99, incoming));
    verify(repository, never()).save(any());
  }

  @Test
  void update_throwsWhenNameBelongsToAnotherCenter() {
    CenterEntity incoming = new CenterEntity();
    incoming.setName("Repetido");
    when(repository.findById(1)).thenReturn(Optional.of(new CenterEntity()));
    when(repository.existsByNameAndCenterIdNot("Repetido", 1)).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> service.updateCenter(1, incoming));
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesExistingEntity() {
    CenterEntity entity = new CenterEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    service.deleteCenter(1);

    verify(repository).delete(entity);
  }

  @Test
  void delete_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.deleteCenter(99));
    verify(repository, never()).delete(any());
  }
}
