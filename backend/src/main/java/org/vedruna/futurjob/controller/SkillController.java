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
import org.vedruna.futurjob.controller.dto.SkillDto;

/**
 * Endpoints de administración de habilidades. Las lecturas las puede hacer cualquier usuario
 * autenticado; crear, editar y borrar solo el rol ADMIN.
 */
@Tag(name = "Skills", description = "Gestión de habilidades")
@Validated
@RequestMapping("/api/v1/skills")
public interface SkillController {

  /**
   * GET /api/v1/skills: devuelve todas las habilidades.
   *
   * @return 200 con la lista de habilidades.
   */
  @GetMapping
  ResponseEntity<List<SkillDto>> getAll();

  /**
   * GET /api/v1/skills/{id}: devuelve una habilidad.
   *
   * @param id identificador de la habilidad.
   * @return 200 con la habilidad, o 404 si no existe.
   */
  @GetMapping("/{id}")
  ResponseEntity<SkillDto> getById(@PathVariable Integer id);

  /**
   * POST /api/v1/skills: crea una habilidad. Solo ADMIN.
   *
   * @param dto datos de la habilidad.
   * @return 201 con la habilidad creada, 400 si los datos no son válidos o 409 si el nombre existe.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping
  ResponseEntity<SkillDto> create(@RequestBody @Valid SkillDto dto);

  /**
   * PUT /api/v1/skills/{id}: edita una habilidad completo. Solo ADMIN.
   *
   * @param id identificador de la habilidad.
   * @param dto nuevos datos de la habilidad.
   * @return 200 con la habilidad actualizada, 400, 404 o 409.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping("/{id}")
  ResponseEntity<SkillDto> update(@PathVariable Integer id, @RequestBody @Valid SkillDto dto);

  /**
   * DELETE /api/v1/skills/{id}: borra una habilidad. Solo ADMIN.
   *
   * @param id identificador de la habilidad.
   * @return 204 sin contenido, 404 si no existe o 409 si está en uso.
   */
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/{id}")
  ResponseEntity<Void> delete(@PathVariable Integer id);
}
