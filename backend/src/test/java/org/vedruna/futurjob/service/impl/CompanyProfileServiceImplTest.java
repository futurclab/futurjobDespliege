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
import org.vedruna.futurjob.persistance.model.CompanyProfileEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.persistance.repository.CompanyProfileRepository;
import org.vedruna.futurjob.persistance.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class CompanyProfileServiceImplTest {

  @Mock private CompanyProfileRepository repository;

  @Mock private UserRepository userRepository;

  @InjectMocks private CompanyProfileServiceImpl service;

  private CompanyProfileEntity profile() {
    CompanyProfileEntity entity = new CompanyProfileEntity();
    entity.setName("Acme");
    entity.setSector("Tecnología");
    entity.setWebsite("https://acme.com");
    entity.setCity("Sevilla");
    entity.setDescription("Empresa de software");
    entity.setCif("A12345678");
    entity.setPhone("600000000");
    entity.setAddress("Calle Sol 1");
    return entity;
  }

  private CompanyProfileEntity otherProfile() {
    CompanyProfileEntity other = new CompanyProfileEntity();
    other.setCompanyProfileId(99);
    return other;
  }

  @Test
  void getAll_returnsAllEntities() {
    List<CompanyProfileEntity> expected = List.of(new CompanyProfileEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllCompanyProfiles());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    CompanyProfileEntity entity = new CompanyProfileEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    assertSame(entity, service.getCompanyProfileById(1));
  }

  @Test
  void getById_throwsWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.getCompanyProfileById(99));
  }

  @Test
  void create_assignsUserAndSaves() {
    CompanyProfileEntity entity = profile();
    UserEntity user = new UserEntity();
    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    when(repository.save(entity)).thenReturn(entity);

    CompanyProfileEntity result = service.createCompanyProfile(entity, 1);

    assertSame(entity, result);
    assertSame(user, entity.getUser());
    verify(repository).save(entity);
  }

  @Test
  void create_throwsWhenNameAlreadyExists() {
    CompanyProfileEntity entity = profile();
    when(repository.findByName("Acme")).thenReturn(Optional.of(otherProfile()));

    assertThrows(DuplicateResourceException.class, () -> service.createCompanyProfile(entity, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenCifAlreadyExists() {
    CompanyProfileEntity entity = profile();
    when(repository.findByCif("A12345678")).thenReturn(Optional.of(otherProfile()));

    assertThrows(DuplicateResourceException.class, () -> service.createCompanyProfile(entity, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenWebsiteAlreadyExists() {
    CompanyProfileEntity entity = profile();
    when(repository.findByWebsite("https://acme.com")).thenReturn(Optional.of(otherProfile()));

    assertThrows(DuplicateResourceException.class, () -> service.createCompanyProfile(entity, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenPhoneAlreadyExists() {
    CompanyProfileEntity entity = profile();
    when(repository.findByPhone("600000000")).thenReturn(Optional.of(otherProfile()));

    assertThrows(DuplicateResourceException.class, () -> service.createCompanyProfile(entity, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenUserAlreadyHasProfile() {
    CompanyProfileEntity entity = profile();
    when(repository.findByUserUserId(1)).thenReturn(Optional.of(otherProfile()));

    assertThrows(DuplicateResourceException.class, () -> service.createCompanyProfile(entity, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenUserDoesNotExist() {
    CompanyProfileEntity entity = profile();
    when(userRepository.findById(1)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.createCompanyProfile(entity, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void update_copiesFieldsAndUserIntoExistingEntity() {
    CompanyProfileEntity existing = new CompanyProfileEntity();
    existing.setCompanyProfileId(10);
    CompanyProfileEntity incoming = profile();
    UserEntity user = new UserEntity();
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    when(repository.findByName("Acme")).thenReturn(Optional.of(existing));
    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    when(repository.save(existing)).thenReturn(existing);

    CompanyProfileEntity result = service.updateCompanyProfile(10, incoming, 1);

    assertSame(existing, result);
    assertEquals("Acme", existing.getName());
    assertEquals("Tecnología", existing.getSector());
    assertEquals("https://acme.com", existing.getWebsite());
    assertEquals("Sevilla", existing.getCity());
    assertEquals("Empresa de software", existing.getDescription());
    assertEquals("A12345678", existing.getCif());
    assertEquals("600000000", existing.getPhone());
    assertEquals("Calle Sol 1", existing.getAddress());
    assertSame(user, existing.getUser());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    CompanyProfileEntity incoming = profile();
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class, () -> service.updateCompanyProfile(99, incoming, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void update_throwsWhenCifBelongsToAnotherProfile() {
    CompanyProfileEntity existing = new CompanyProfileEntity();
    existing.setCompanyProfileId(10);
    CompanyProfileEntity incoming = profile();
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    when(repository.findByCif("A12345678")).thenReturn(Optional.of(otherProfile()));

    assertThrows(
        DuplicateResourceException.class, () -> service.updateCompanyProfile(10, incoming, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesExistingEntity() {
    CompanyProfileEntity entity = new CompanyProfileEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    service.deleteCompanyProfile(1);

    verify(repository).delete(entity);
  }

  @Test
  void delete_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.deleteCompanyProfile(99));
    verify(repository, never()).delete(any());
  }
}
