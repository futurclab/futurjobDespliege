package org.vedruna.futurjob.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
import org.vedruna.futurjob.persistance.model.AdminProfileEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.persistance.repository.AdminProfileRepository;
import org.vedruna.futurjob.persistance.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AdminProfileServiceImplTest {

  @Mock private AdminProfileRepository repository;

  @Mock private UserRepository userRepository;

  @InjectMocks private AdminProfileServiceImpl service;

  private void stubRelations() {
    when(userRepository.findById(1)).thenReturn(Optional.of(new UserEntity()));
  }

  private AdminProfileEntity filled() {
    AdminProfileEntity entity = new AdminProfileEntity();
    entity.setName("Laura");
    entity.setSurname("García");
    return entity;
  }

  @Test
  void getAll_returnsAllEntities() {
    List<AdminProfileEntity> expected = List.of(new AdminProfileEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllAdminProfiles());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    AdminProfileEntity entity = new AdminProfileEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    assertSame(entity, service.getAdminProfileById(1));
  }

  @Test
  void getById_throwsWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.getAdminProfileById(99));
  }

  @Test
  void create_assignsRelationsAndSaves() {
    AdminProfileEntity entity = filled();
    stubRelations();
    when(repository.save(entity)).thenReturn(entity);

    AdminProfileEntity result = service.createAdminProfile(entity, 1);

    assertSame(entity, result);
    assertNotNull(entity.getUser());
    verify(repository).save(entity);
  }

  @Test
  void create_throwsWhenAlreadyExists() {
    AdminProfileEntity other = new AdminProfileEntity();
    other.setAdminProfileId(99);
    when(repository.findByUserUserId(1)).thenReturn(Optional.of(other));

    assertThrows(DuplicateResourceException.class, () -> service.createAdminProfile(filled(), 1));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenUserDoesNotExist() {
    when(userRepository.findById(1)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.createAdminProfile(filled(), 1));
    verify(repository, never()).save(any());
  }

  @Test
  void update_copiesFieldsAndRelationsIntoExistingEntity() {
    AdminProfileEntity existing = new AdminProfileEntity();
    existing.setAdminProfileId(10);
    AdminProfileEntity incoming = filled();
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    when(repository.findByUserUserId(1)).thenReturn(Optional.of(existing));
    stubRelations();
    when(repository.save(existing)).thenReturn(existing);

    AdminProfileEntity result = service.updateAdminProfile(10, incoming, 1);

    assertSame(existing, result);
    assertEquals("Laura", existing.getName());
    assertEquals("García", existing.getSurname());
    assertNotNull(existing.getUser());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class, () -> service.updateAdminProfile(99, filled(), 1));
    verify(repository, never()).save(any());
  }

  @Test
  void update_throwsWhenAnotherEntityAlreadyExists() {
    AdminProfileEntity existing = new AdminProfileEntity();
    existing.setAdminProfileId(10);
    AdminProfileEntity other = new AdminProfileEntity();
    other.setAdminProfileId(99);
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    when(repository.findByUserUserId(1)).thenReturn(Optional.of(other));

    assertThrows(
        DuplicateResourceException.class, () -> service.updateAdminProfile(10, filled(), 1));
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesExistingEntity() {
    AdminProfileEntity entity = new AdminProfileEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    service.deleteAdminProfile(1);

    verify(repository).delete(entity);
  }

  @Test
  void delete_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.deleteAdminProfile(99));
    verify(repository, never()).delete(any());
  }
}
