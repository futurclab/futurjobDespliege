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
import org.vedruna.futurjob.persistance.model.BranchEntity;
import org.vedruna.futurjob.persistance.repository.BranchRepository;

@ExtendWith(MockitoExtension.class)
class BranchServiceImplTest {

  @Mock private BranchRepository repository;

  @InjectMocks private BranchServiceImpl service;

  @Test
  void getAll_returnsAllEntities() {
    List<BranchEntity> expected = List.of(new BranchEntity(), new BranchEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllBranches());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    BranchEntity entity = new BranchEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    assertSame(entity, service.getBranchById(1));
  }

  @Test
  void getById_throwsWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.getBranchById(99));
  }

  @Test
  void create_savesAndReturnsEntity() {
    BranchEntity entity = new BranchEntity();
    entity.setName("Nuevo");
    when(repository.existsByName("Nuevo")).thenReturn(false);
    when(repository.save(entity)).thenReturn(entity);

    assertSame(entity, service.createBranch(entity));
    verify(repository).save(entity);
  }

  @Test
  void create_throwsWhenNameAlreadyExists() {
    BranchEntity entity = new BranchEntity();
    entity.setName("Repetido");
    when(repository.existsByName("Repetido")).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> service.createBranch(entity));
    verify(repository, never()).save(any());
  }

  @Test
  void update_copiesFieldsIntoExistingEntityAndSavesIt() {
    BranchEntity existing = new BranchEntity();
    existing.setName("Old");
    BranchEntity incoming = new BranchEntity();
    incoming.setName("New");
    when(repository.findById(1)).thenReturn(Optional.of(existing));
    when(repository.existsByNameAndBranchIdNot("New", 1)).thenReturn(false);
    when(repository.save(existing)).thenReturn(existing);

    BranchEntity result = service.updateBranch(1, incoming);

    assertSame(existing, result);
    assertEquals("New", existing.getName());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    BranchEntity incoming = new BranchEntity();
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.updateBranch(99, incoming));
    verify(repository, never()).save(any());
  }

  @Test
  void update_throwsWhenNameBelongsToAnotherEntity() {
    BranchEntity incoming = new BranchEntity();
    incoming.setName("Repetido");
    when(repository.findById(1)).thenReturn(Optional.of(new BranchEntity()));
    when(repository.existsByNameAndBranchIdNot("Repetido", 1)).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> service.updateBranch(1, incoming));
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesExistingEntity() {
    BranchEntity entity = new BranchEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    service.deleteBranch(1);

    verify(repository).delete(entity);
  }

  @Test
  void delete_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.deleteBranch(99));
    verify(repository, never()).delete(any());
  }
}
