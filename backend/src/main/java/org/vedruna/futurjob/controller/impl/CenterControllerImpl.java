package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.CenterController;
import org.vedruna.futurjob.controller.converter.CenterConverter;
import org.vedruna.futurjob.controller.dto.CenterDto;
import org.vedruna.futurjob.service.CenterService;

/** Implementación de {@link CenterController}: convierte DTO a entidad y delega en el servicio. */
@CrossOrigin
@RestController
@AllArgsConstructor
public class CenterControllerImpl implements CenterController {

  /** Servicio con la lógica de centros. */
  private final CenterService centerService;

  /** Converter entre entidad y DTO. */
  private final CenterConverter centerConverter;

  @Override
  public ResponseEntity<List<CenterDto>> getAll() {
    return ResponseEntity.ok(centerConverter.toDtoList(centerService.getAllCenters()));
  }

  @Override
  public ResponseEntity<CenterDto> getById(Integer id) {
    return ResponseEntity.ok(centerConverter.toDto(centerService.getCenterById(id)));
  }

  @Override
  public ResponseEntity<CenterDto> create(CenterDto dto) {
    CenterDto created =
        centerConverter.toDto(centerService.createCenter(centerConverter.toEntity(dto)));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @Override
  public ResponseEntity<CenterDto> update(Integer id, CenterDto dto) {
    return ResponseEntity.ok(
        centerConverter.toDto(centerService.updateCenter(id, centerConverter.toEntity(dto))));
  }

  @Override
  public ResponseEntity<Void> delete(Integer id) {
    centerService.deleteCenter(id);
    return ResponseEntity.noContent().build();
  }
}
