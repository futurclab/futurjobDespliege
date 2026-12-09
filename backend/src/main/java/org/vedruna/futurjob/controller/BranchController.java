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
import org.vedruna.futurjob.controller.dto.BranchDto;

/**
 * Endpoints de administración de ramas. Las lecturas las puede hacer cualquier usuario autenticado;
 * crear, editar y borrar solo el rol ADMIN.
 */
@Tag(name = "Branches", description = "Gestión de ramas")
@Validated
@RequestMapping("/api/v1/branches")
public interface BranchController {

  /**
   * GET /api/v1/branches: devuelve todas las ramas.
   *
   * @return 200 con la lista de ramas.
   */
  @GetMapping
  ResponseEntity<List<BranchDto>> getAll();

  /**
   * GET /api/v1/branches/{id}: devuelve una rama.
   *
   * @param id identificador de la rama.
   * @return 200 con la rama, o 404 si no existe.
   */
  @GetMapping("/{id}")
  ResponseEntity<BranchDto> getById(@PathVariable Integer id);

  /**
   * POST /api/v1/branches: crea una rama. Solo ADMIN.
   *
   * @param dto datos de la rama.
   * @return 201 con la rama creada, 400 si los datos no son válidos o 409 si el nombre existe.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  ResponseEntity<BranchDto> create(@RequestBody @Valid BranchDto dto);

  /**
   * PUT /api/v1/branches/{id}: edita una rama completo. Solo ADMIN.
   *
   * @param id identificador de la rama.
   * @param dto nuevos datos de la rama.
   * @return 200 con la rama actualizada, 400, 404 o 409.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping("/{id}")
  ResponseEntity<BranchDto> update(@PathVariable Integer id, @RequestBody @Valid BranchDto dto);

  /**
   * DELETE /api/v1/branches/{id}: borra una rama. Solo ADMIN.
   *
   * @param id identificador de la rama.
   * @return 204 sin contenido, 404 si no existe o 409 si está en uso.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/{id}")
  ResponseEntity<Void> delete(@PathVariable Integer id);
}
