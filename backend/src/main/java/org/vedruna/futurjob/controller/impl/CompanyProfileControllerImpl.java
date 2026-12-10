package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.CompanyProfileController;
import org.vedruna.futurjob.controller.converter.CompanyProfileConverter;
import org.vedruna.futurjob.controller.dto.CompanyProfileDto;
import org.vedruna.futurjob.service.CompanyProfileService;

/**
 * Implementación de {@link CompanyProfileController}: convierte DTO a entidad y delega en el
 * servicio, pasándole el id del usuario.
 */
@CrossOrigin
@RestController
@AllArgsConstructor
public class CompanyProfileControllerImpl implements CompanyProfileController {

  /** Servicio con la lógica de perfiles de empresa. */
  private final CompanyProfileService companyProfileService;

  /** Converter entre entidad y DTO. */
  private final CompanyProfileConverter companyProfileConverter;

  @Override
  public ResponseEntity<List<CompanyProfileDto>> getAll() {
    return ResponseEntity.ok(
        companyProfileConverter.toDtoList(companyProfileService.getAllCompanyProfiles()));
  }

  @Override
  public ResponseEntity<CompanyProfileDto> getById(Integer id) {
    return ResponseEntity.ok(
        companyProfileConverter.toDto(companyProfileService.getCompanyProfileById(id)));
  }

  @Override
  public ResponseEntity<CompanyProfileDto> create(CompanyProfileDto dto) {
    CompanyProfileDto created =
        companyProfileConverter.toDto(
            companyProfileService.createCompanyProfile(
                companyProfileConverter.toEntity(dto), dto.getUserId()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @Override
  public ResponseEntity<CompanyProfileDto> update(Integer id, CompanyProfileDto dto) {
    return ResponseEntity.ok(
        companyProfileConverter.toDto(
            companyProfileService.updateCompanyProfile(
                id, companyProfileConverter.toEntity(dto), dto.getUserId())));
  }

  @Override
  public ResponseEntity<Void> delete(Integer id) {
    companyProfileService.deleteCompanyProfile(id);
    return ResponseEntity.noContent().build();
  }
}
