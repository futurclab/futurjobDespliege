package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.ApplicationController;
import org.vedruna.futurjob.controller.converter.ApplicationConverter;
import org.vedruna.futurjob.controller.dto.ApplicationDto;
import org.vedruna.futurjob.service.ApplicationService;

/**
 * Implementación de {@link ApplicationController}: convierte DTO a entidad y delega en el servicio,
 * pasándole los ids de las relaciones.
 */
@CrossOrigin
@RestController
@AllArgsConstructor
public class ApplicationControllerImpl implements ApplicationController {

  /** Servicio con la lógica de solicitudes. */
  private final ApplicationService applicationService;

  /** Converter entre entidad y DTO. */
  private final ApplicationConverter applicationConverter;

  @Override
  public ResponseEntity<List<ApplicationDto>> getAll() {
    return ResponseEntity.ok(
        applicationConverter.toDtoList(applicationService.getAllApplications()));
  }

  @Override
  public ResponseEntity<ApplicationDto> getById(Integer id) {
    return ResponseEntity.ok(applicationConverter.toDto(applicationService.getApplicationById(id)));
  }

  @Override
  public ResponseEntity<ApplicationDto> create(ApplicationDto dto) {
    ApplicationDto created =
        applicationConverter.toDto(
            applicationService.createApplication(
                applicationConverter.toEntity(dto), dto.getOfferId(), dto.getStudentId()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @Override
  public ResponseEntity<ApplicationDto> update(Integer id, ApplicationDto dto) {
    return ResponseEntity.ok(
        applicationConverter.toDto(
            applicationService.updateApplication(
                id, applicationConverter.toEntity(dto), dto.getOfferId(), dto.getStudentId())));
  }

  @Override
  public ResponseEntity<Void> delete(Integer id) {
    applicationService.deleteApplication(id);
    return ResponseEntity.noContent().build();
  }
}
