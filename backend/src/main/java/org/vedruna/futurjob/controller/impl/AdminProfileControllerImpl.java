package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.AdminProfileController;
import org.vedruna.futurjob.controller.converter.AdminProfileConverter;
import org.vedruna.futurjob.controller.dto.AdminProfileDto;
import org.vedruna.futurjob.service.AdminProfileService;

/**
 * Implementación de {@link AdminProfileController}: convierte DTO a entidad y delega en el
 * servicio, pasándole los ids de las relaciones.
 */
@CrossOrigin
@RestController
@AllArgsConstructor
public class AdminProfileControllerImpl implements AdminProfileController {

  /** Servicio con la lógica de perfiles de administrador. */
  private final AdminProfileService adminProfileService;

  /** Converter entre entidad y DTO. */
  private final AdminProfileConverter adminProfileConverter;

  @Override
  public ResponseEntity<List<AdminProfileDto>> getAll() {
    return ResponseEntity.ok(
        adminProfileConverter.toDtoList(adminProfileService.getAllAdminProfiles()));
  }

  @Override
  public ResponseEntity<AdminProfileDto> getById(Integer id) {
    return ResponseEntity.ok(
        adminProfileConverter.toDto(adminProfileService.getAdminProfileById(id)));
  }

  @Override
  public ResponseEntity<AdminProfileDto> create(AdminProfileDto dto) {
    AdminProfileDto created =
        adminProfileConverter.toDto(
            adminProfileService.createAdminProfile(
                adminProfileConverter.toEntity(dto), dto.getUserId()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @Override
  public ResponseEntity<AdminProfileDto> update(Integer id, AdminProfileDto dto) {
    return ResponseEntity.ok(
        adminProfileConverter.toDto(
            adminProfileService.updateAdminProfile(
                id, adminProfileConverter.toEntity(dto), dto.getUserId())));
  }

  @Override
  public ResponseEntity<Void> delete(Integer id) {
    adminProfileService.deleteAdminProfile(id);
    return ResponseEntity.noContent().build();
  }
}
