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
import org.vedruna.futurjob.persistance.model.CycleEntity;
import org.vedruna.futurjob.persistance.repository.BranchRepository;
import org.vedruna.futurjob.persistance.repository.CycleRepository;

@ExtendWith(MockitoExtension.class)
class CycleServiceImplTest {

  @Mock private CycleRepository repository;

  @Mock private BranchRepository branchRepository;

  @InjectMocks private CycleServiceImpl service;

  @Test
  void getAll_returnsAllEntities() {
    List<CycleEntity> expected = List.of(new CycleEntity(), new CycleEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllCycles());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    CycleEntity entity = new CycleEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    assertSame(entity, service.getCycleById(1));
  }

  @Test
  void getById_throwsWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.getCycleById(99));
  }

  @Test
  void create_assignsBranchAndSaves() {
    CycleEntity entity = new CycleEntity();
    entity.setName("DAW");
    BranchEntity branch = new BranchEntity();
    when(repository.existsByName("DAW")).thenReturn(false);
    when(branchRepository.findById(1)).thenReturn(Optional.of(branch));
    when(repository.save(entity)).thenReturn(entity);

    CycleEntity result = service.createCycle(entity, 1);

    assertSame(entity, result);
    assertSame(branch, entity.getBranch());
    verify(repository).save(entity);
  }

  @Test
  void create_throwsWhenNameAlreadyExists() {
    CycleEntity entity = new CycleEntity();
    entity.setName("DAW");
    when(repository.existsByName("DAW")).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> service.createCycle(entity, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenBranchDoesNotExist() {
    CycleEntity entity = new CycleEntity();
    entity.setName("DAW");
    when(repository.existsByName("DAW")).thenReturn(false);
    when(branchRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.createCycle(entity, 99));
    verify(repository, never()).save(any());
  }

  @Test
  void update_copiesFieldsAndBranchIntoExistingEntity() {
    CycleEntity existing = new CycleEntity();
    existing.setName("Old");
    CycleEntity incoming = new CycleEntity();
    incoming.setName("New");
    BranchEntity branch = new BranchEntity();
    when(repository.findById(1)).thenReturn(Optional.of(existing));
    when(repository.existsByNameAndCycleIdNot("New", 1)).thenReturn(false);
    when(branchRepository.findById(2)).thenReturn(Optional.of(branch));
    when(repository.save(existing)).thenReturn(existing);

    CycleEntity result = service.updateCycle(1, incoming, 2);

    assertSame(existing, result);
    assertEquals("New", existing.getName());
    assertSame(branch, existing.getBranch());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    CycleEntity incoming = new CycleEntity();
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.updateCycle(99, incoming, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void update_throwsWhenNameBelongsToAnotherCycle() {
    CycleEntity incoming = new CycleEntity();
    incoming.setName("Repetido");
    when(repository.findById(1)).thenReturn(Optional.of(new CycleEntity()));
    when(repository.existsByNameAndCycleIdNot("Repetido", 1)).thenReturn(true);

    assertThrows(DuplicateResourceException.class, () -> service.updateCycle(1, incoming, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesExistingEntity() {
    CycleEntity entity = new CycleEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    service.deleteCycle(1);

    verify(repository).delete(entity);
  }

  @Test
  void delete_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.deleteCycle(99));
    verify(repository, never()).delete(any());
  }
}
