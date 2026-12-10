package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.CycleController;
import org.vedruna.futurjob.controller.converter.CycleConverter;
import org.vedruna.futurjob.controller.dto.CycleDto;
import org.vedruna.futurjob.service.CycleService;

/** Implementación de {@link CycleController}: convierte DTO a entidad y delega en el servicio. */
@CrossOrigin
@RestController
@AllArgsConstructor
public class CycleControllerImpl implements CycleController {

  /** Servicio con la lógica de ciclos. */
  private final CycleService cycleService;

  /** Converter entre entidad y DTO. */
  private final CycleConverter cycleConverter;

  @Override
  public ResponseEntity<List<CycleDto>> getAll() {
    return ResponseEntity.ok(cycleConverter.toDtoList(cycleService.getAllCycles()));
  }

  @Override
  public ResponseEntity<CycleDto> getById(Integer id) {
    return ResponseEntity.ok(cycleConverter.toDto(cycleService.getCycleById(id)));
  }

  @Override
  public ResponseEntity<CycleDto> create(CycleDto dto) {
    CycleDto created =
        cycleConverter.toDto(
            cycleService.createCycle(cycleConverter.toEntity(dto), dto.getBranchId()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @Override
  public ResponseEntity<CycleDto> update(Integer id, CycleDto dto) {
    return ResponseEntity.ok(
        cycleConverter.toDto(
            cycleService.updateCycle(id, cycleConverter.toEntity(dto), dto.getBranchId())));
  }

  @Override
  public ResponseEntity<Void> delete(Integer id) {
    cycleService.deleteCycle(id);
    return ResponseEntity.noContent().build();
  }
}
