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
import org.vedruna.futurjob.controller.dto.CycleDto;

/**
 * Endpoints de administración de ciclos formativos. Las lecturas las puede hacer cualquier usuario
 * autenticado; crear, editar y borrar solo el rol ADMIN.
 */
@Tag(name = "Cycles", description = "Gestión de ciclos formativos")
@Validated
@RequestMapping("/api/v1/cycles")
public interface CycleController {

  /**
   * GET /api/v1/cycles: devuelve todos los ciclos.
   *
   * @return 200 con la lista de ciclos.
   */
  @GetMapping
  ResponseEntity<List<CycleDto>> getAll();

  /**
   * GET /api/v1/cycles/{id}: devuelve un ciclo.
   *
   * @param id identificador del ciclo.
   * @return 200 con el ciclo, o 404 si no existe.
   */
  @GetMapping("/{id}")
  ResponseEntity<CycleDto> getById(@PathVariable Integer id);

  /**
   * POST /api/v1/cycles: crea un ciclo. Solo ADMIN.
   *
   * @param dto datos del ciclo (incluye el id de su rama).
   * @return 201 con el ciclo creado, 400 si los datos no son válidos, 404 si la rama no existe o
   *     409 si el nombre existe.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  ResponseEntity<CycleDto> create(@RequestBody @Valid CycleDto dto);

  /**
   * PUT /api/v1/cycles/{id}: edita un ciclo completo. Solo ADMIN.
   *
   * @param id identificador del ciclo.
   * @param dto nuevos datos del ciclo.
   * @return 200 con el ciclo actualizado, 400, 404 o 409.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping("/{id}")
  ResponseEntity<CycleDto> update(@PathVariable Integer id, @RequestBody @Valid CycleDto dto);

  /**
   * DELETE /api/v1/cycles/{id}: borra un ciclo. Solo ADMIN.
   *
   * @param id identificador del ciclo.
   * @return 204 sin contenido, 404 si no existe o 409 si está en uso.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/{id}")
  ResponseEntity<Void> delete(@PathVariable Integer id);
}
