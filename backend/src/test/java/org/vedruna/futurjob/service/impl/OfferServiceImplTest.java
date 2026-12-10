package org.vedruna.futurjob.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.BranchEntity;
import org.vedruna.futurjob.persistance.model.CompanyProfileEntity;
import org.vedruna.futurjob.persistance.model.OfferEntity;
import org.vedruna.futurjob.persistance.repository.BranchRepository;
import org.vedruna.futurjob.persistance.repository.CompanyProfileRepository;
import org.vedruna.futurjob.persistance.repository.OfferRepository;

@ExtendWith(MockitoExtension.class)
class OfferServiceImplTest {

  @Mock private OfferRepository repository;

  @Mock private BranchRepository branchRepository;

  @Mock private CompanyProfileRepository companyProfileRepository;

  @InjectMocks private OfferServiceImpl service;

  private void stubRelations() {
    when(branchRepository.findById(1)).thenReturn(Optional.of(new BranchEntity()));
    when(companyProfileRepository.findById(1)).thenReturn(Optional.of(new CompanyProfileEntity()));
  }

  private OfferEntity filled() {
    OfferEntity entity = new OfferEntity();
    entity.setTitle("Prácticas de desarrollo web");
    entity.setDescription("Prácticas en una empresa de software");
    entity.setTasks("Desarrollo de APIs REST");
    entity.setRequirements("Conocimientos de Java y Spring");
    entity.setCity("Sevilla");
    entity.setPaid(true);
    entity.setPublicationDate(LocalDate.of(2026, 1, 15));
    entity.setSchedule("Mañanas");
    entity.setStatus("ABIERTA");
    entity.setModerationStatus("APROBADA");
    entity.setSalary(new BigDecimal("500.00"));
    return entity;
  }

  @Test
  void getAll_returnsAllEntities() {
    List<OfferEntity> expected = List.of(new OfferEntity());
    when(repository.findAll()).thenReturn(expected);

    assertEquals(expected, service.getAllOffers());
  }

  @Test
  void getById_returnsEntityWhenFound() {
    OfferEntity entity = new OfferEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    assertSame(entity, service.getOfferById(1));
  }

  @Test
  void getById_throwsWhenNotFound() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.getOfferById(99));
  }

  @Test
  void create_assignsRelationsAndSaves() {
    OfferEntity entity = filled();
    stubRelations();
    when(repository.save(entity)).thenReturn(entity);

    OfferEntity result = service.createOffer(entity, 1, 1);

    assertSame(entity, result);
    assertNotNull(entity.getBranch());
    assertNotNull(entity.getCompany());
    verify(repository).save(entity);
  }

  @Test
  void create_throwsWhenBranchDoesNotExist() {
    when(branchRepository.findById(1)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.createOffer(filled(), 1, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void create_throwsWhenCompanyProfileDoesNotExist() {
    when(branchRepository.findById(1)).thenReturn(Optional.of(new BranchEntity()));
    when(companyProfileRepository.findById(1)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.createOffer(filled(), 1, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void update_copiesFieldsAndRelationsIntoExistingEntity() {
    OfferEntity existing = new OfferEntity();
    existing.setOfferId(10);
    OfferEntity incoming = filled();
    when(repository.findById(10)).thenReturn(Optional.of(existing));
    stubRelations();
    when(repository.save(existing)).thenReturn(existing);

    OfferEntity result = service.updateOffer(10, incoming, 1, 1);

    assertSame(existing, result);
    assertEquals("Prácticas de desarrollo web", existing.getTitle());
    assertEquals("Prácticas en una empresa de software", existing.getDescription());
    assertEquals("Desarrollo de APIs REST", existing.getTasks());
    assertEquals("Conocimientos de Java y Spring", existing.getRequirements());
    assertEquals("Sevilla", existing.getCity());
    assertEquals(true, existing.getPaid());
    assertEquals(LocalDate.of(2026, 1, 15), existing.getPublicationDate());
    assertEquals("Mañanas", existing.getSchedule());
    assertEquals("ABIERTA", existing.getStatus());
    assertEquals("APROBADA", existing.getModerationStatus());
    assertEquals(new BigDecimal("500.00"), existing.getSalary());
    assertNotNull(existing.getBranch());
    assertNotNull(existing.getCompany());
    verify(repository).save(existing);
  }

  @Test
  void update_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.updateOffer(99, filled(), 1, 1));
    verify(repository, never()).save(any());
  }

  @Test
  void delete_deletesExistingEntity() {
    OfferEntity entity = new OfferEntity();
    when(repository.findById(1)).thenReturn(Optional.of(entity));

    service.deleteOffer(1);

    verify(repository).delete(entity);
  }

  @Test
  void delete_throwsWhenEntityDoesNotExist() {
    when(repository.findById(99)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.deleteOffer(99));
    verify(repository, never()).delete(any());
  }
}
