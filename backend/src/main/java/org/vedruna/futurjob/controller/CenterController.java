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
import org.vedruna.futurjob.controller.dto.CenterDto;

/**
 * Endpoints de administración de centros educativos. Las lecturas las puede hacer cualquier usuario
 * autenticado; crear, editar y borrar solo el rol ADMIN.
 */
@Tag(name = "Centers", description = "Gestión de centros educativos")
@Validated
@RequestMapping("/api/v1/centers")
public interface CenterController {

  /**
   * GET /api/v1/centers: devuelve todos los centros.
   *
   * @return 200 con la lista de centros.
   */
  @GetMapping
  ResponseEntity<List<CenterDto>> getAll();

  /**
   * GET /api/v1/centers/{id}: devuelve un centro.
   *
   * @param id identificador del centro.
   * @return 200 con el centro, o 404 si no existe.
   */
  @GetMapping("/{id}")
  ResponseEntity<CenterDto> getById(@PathVariable Integer id);

  /**
   * POST /api/v1/centers: crea un centro. Solo ADMIN.
   *
   * @param dto datos del centro.
   * @return 201 con el centro creado, 400 si los datos no son válidos o 409 si el nombre existe.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  ResponseEntity<CenterDto> create(@RequestBody @Valid CenterDto dto);

  /**
   * PUT /api/v1/centers/{id}: edita un centro completo. Solo ADMIN.
   *
   * @param id identificador del centro.
   * @param dto nuevos datos del centro.
   * @return 200 con el centro actualizado, 400, 404 o 409.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping("/{id}")
  ResponseEntity<CenterDto> update(@PathVariable Integer id, @RequestBody @Valid CenterDto dto);

  /**
   * DELETE /api/v1/centers/{id}: borra un centro. Solo ADMIN.
   *
   * @param id identificador del centro.
   * @return 204 sin contenido, o 404 si no existe.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/{id}")
  ResponseEntity<Void> delete(@PathVariable Integer id);
}
