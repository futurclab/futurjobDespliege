package org.vedruna.futurjob.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.ApplicationEntity;
import org.vedruna.futurjob.persistance.model.OfferEntity;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;
import org.vedruna.futurjob.persistance.repository.ApplicationRepository;
import org.vedruna.futurjob.persistance.repository.OfferRepository;
import org.vedruna.futurjob.persistance.repository.StudentProfileRepository;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceImplTest {

  @Mock private ApplicationRepository repository;

  @Mock private OfferRepository offerRepository;

  @Mock private StudentProfileRepository studentProfileRepository;

  @InjectMocks private ApplicationServiceImpl service;

  private void stubRelations() {
    when(offerRepository.findById(1)).thenReturn(Optional.of(new OfferEntity()));
    when(studentProfileRepository.findById(2)).thenReturn(Optional.of(new StudentProfileEntity()));
  }

  private ApplicationEntity filled() {
    ApplicationEntity entity = new ApplicationEntity();
    entity.setApplicationDate(LocalDate.of(2026, 2, 1));
    entity.setStatus("PENDIENTE");
    entity.setMessage("Me interesa mucho esta oferta");
    return entity;
  }

  @Test
  void getAll_returnsAllEntities() {
    List<ApplicationEntity> expected = List.of(new ApplicationEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllApplications());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    ApplicationEntity entity = new ApplicationEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    assertSame(entity, service.getApplicationById(1));
  }

  @Test
  void getById_throwsWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.getApplicationById(99));
  }

  @Test
  void create_assignsRelationsAndSaves() {
    ApplicationEntity entity = filled();
    stubRelations();
    when(repository.save(entity)).thenReturn(entity);

    ApplicationEntity result = service.createApplication(entity, 1, 2);

    assertSame(entity, result);
    assertNotNull(entity.getOffer());
    assertNotNull(entity.getStudent());
    verify(repository).save(entity);
  }

  @Test
  void create_throwsWhenAlreadyExists() {
    ApplicationEntity other = new ApplicationEntity();
    other.setApplicationId(99);
    when(repository.findByOfferOfferIdAndStudentStudentProfileId(1, 2))
        .thenReturn(Optional.of(other));

    assertThrows(DuplicateResourceException.class, () -> service.createApplication(filled(), 1, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenOfferDoesNotExist() {
    when(offerRepository.findById(1)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.createApplication(filled(), 1, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenStudentProfileDoesNotExist() {
    when(offerRepository.findById(1)).thenReturn(Optional.of(new OfferEntity()));
    when(studentProfileRepository.findById(2)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.createApplication(filled(), 1, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void update_copiesFieldsAndRelationsIntoExistingEntity() {
    ApplicationEntity existing = new ApplicationEntity();
    existing.setApplicationId(10);
    ApplicationEntity incoming = filled();
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    when(repository.findByOfferOfferIdAndStudentStudentProfileId(1, 2))
        .thenReturn(Optional.of(existing));
    stubRelations();
    when(repository.save(existing)).thenReturn(existing);

    ApplicationEntity result = service.updateApplication(10, incoming, 1, 2);

    assertSame(existing, result);
    assertEquals(LocalDate.of(2026, 2, 1), existing.getApplicationDate());
    assertEquals("PENDIENTE", existing.getStatus());
    assertEquals("Me interesa mucho esta oferta", existing.getMessage());
    assertNotNull(existing.getOffer());
    assertNotNull(existing.getStudent());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class, () -> service.updateApplication(99, filled(), 1, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void update_throwsWhenAnotherEntityAlreadyExists() {
    ApplicationEntity existing = new ApplicationEntity();
    existing.setApplicationId(10);
    ApplicationEntity other = new ApplicationEntity();
    other.setApplicationId(99);
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    when(repository.findByOfferOfferIdAndStudentStudentProfileId(1, 2))
        .thenReturn(Optional.of(other));

    assertThrows(
        DuplicateResourceException.class, () -> service.updateApplication(10, filled(), 1, 2));
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesExistingEntity() {
    ApplicationEntity entity = new ApplicationEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    service.deleteApplication(1);

    verify(repository).delete(entity);
  }

  @Test
  void delete_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.deleteApplication(99));
    verify(repository, never()).delete(any());
  }
}
