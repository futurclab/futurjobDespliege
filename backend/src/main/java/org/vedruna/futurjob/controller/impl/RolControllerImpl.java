package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.RolController;
import org.vedruna.futurjob.controller.converter.RolConverter;
import org.vedruna.futurjob.controller.dto.RolDto;
import org.vedruna.futurjob.service.RolService;

/** Implementación de {@link RolController}: convierte DTO a entidad y delega en el servicio. */
@CrossOrigin
@RestController
@AllArgsConstructor
public class RolControllerImpl implements RolController {

  /** Servicio con la lógica de roles. */
  private final RolService rolService;

  /** Converter entre entidad y DTO. */
  private final RolConverter rolConverter;

  @Override
  public ResponseEntity<List<RolDto>> getAll() {
    return ResponseEntity.ok(rolConverter.toDtoList(rolService.getAllRoles()));
  }

  @Override
  public ResponseEntity<RolDto> getById(Integer id) {
    return ResponseEntity.ok(rolConverter.toDto(rolService.getRolById(id)));
  }

  @Override
  public ResponseEntity<RolDto> create(RolDto dto) {
    RolDto created = rolConverter.toDto(rolService.createRol(rolConverter.toEntity(dto)));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @Override
  public ResponseEntity<RolDto> update(Integer id, RolDto dto) {
    return ResponseEntity.ok(
        rolConverter.toDto(rolService.updateRol(id, rolConverter.toEntity(dto))));
  }

  @Override
  public ResponseEntity<Void> delete(Integer id) {
    rolService.deleteRol(id);
    return ResponseEntity.noContent().build();
  }
}
