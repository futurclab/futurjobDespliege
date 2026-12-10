package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.BranchController;
import org.vedruna.futurjob.controller.converter.BranchConverter;
import org.vedruna.futurjob.controller.dto.BranchDto;
import org.vedruna.futurjob.service.BranchService;

/** Implementación de {@link BranchController}: convierte DTO a entidad y delega en el servicio. */
@CrossOrigin
@RestController
@AllArgsConstructor
public class BranchControllerImpl implements BranchController {

  /** Servicio con la lógica de ramas. */
  private final BranchService branchService;

  /** Converter entre entidad y DTO. */
  private final BranchConverter branchConverter;

  @Override
  public ResponseEntity<List<BranchDto>> getAll() {
    return ResponseEntity.ok(branchConverter.toDtoList(branchService.getAllBranches()));
  }

  @Override
  public ResponseEntity<BranchDto> getById(Integer id) {
    return ResponseEntity.ok(branchConverter.toDto(branchService.getBranchById(id)));
  }

  @Override
  public ResponseEntity<BranchDto> create(BranchDto dto) {
    BranchDto created =
        branchConverter.toDto(branchService.createBranch(branchConverter.toEntity(dto)));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @Override
  public ResponseEntity<BranchDto> update(Integer id, BranchDto dto) {
    return ResponseEntity.ok(
        branchConverter.toDto(branchService.updateBranch(id, branchConverter.toEntity(dto))));
  }

  @Override
  public ResponseEntity<Void> delete(Integer id) {
    branchService.deleteBranch(id);
    return ResponseEntity.noContent().build();
  }
}
