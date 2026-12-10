package org.vedruna.futurjob.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.vedruna.futurjob.controller.dto.AdminProfileDto;

/**
 * Endpoints de administración de perfiles de administrador. Contienen datos sensibles, así que
 * todos los endpoints son solo para el rol ADMIN.
 */
@Tag(name = "AdminProfiles", description = "Gestión de perfiles de administrador")
@Validated
@RequestMapping("/api/v1/admin-profiles")
public interface AdminProfileController {

  /**
   * GET /api/v1/admin-profiles: devuelve todos los registros.
   *
   * @return 200 con la lista.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping
  ResponseEntity<List<AdminProfileDto>> getAll();

  /**
   * GET /api/v1/admin-profiles/{id}: devuelve un registro.
   *
   * @param id identificador del registro.
   * @return 200 con el registro, o 404 si no existe.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/{id}")
  ResponseEntity<AdminProfileDto> getById(@PathVariable Integer id);

  /**
   * POST /api/v1/admin-profiles: crea un registro. Solo ADMIN.
   *
   * @param dto datos del registro (incluye los ids de sus relaciones).
   * @return 201 con el registro creado, 400 si los datos no son válidos, 404 si alguna relación no
   *     existe o 409 si ya existe un registro equivalente.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  ResponseEntity<AdminProfileDto> create(@RequestBody @Valid AdminProfileDto dto);

  /**
   * PUT /api/v1/admin-profiles/{id}: edita un registro completo. Solo ADMIN.
   *
   * @param id identificador del registro.
   * @param dto nuevos datos del registro.
   * @return 200 con el registro actualizado, 400, 404 o 409.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping("/{id}")
  ResponseEntity<AdminProfileDto> update(
      @PathVariable Integer id, @RequestBody @Valid AdminProfileDto dto);

  /**
   * DELETE /api/v1/admin-profiles/{id}: borra un registro. Solo ADMIN.
   *
   * @param id identificador del registro.
   * @return 204 sin contenido, 404 si no existe o 409 si está en uso.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/{id}")
  ResponseEntity<Void> delete(@PathVariable Integer id);
}
