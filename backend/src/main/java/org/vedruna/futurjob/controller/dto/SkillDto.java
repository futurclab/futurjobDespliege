package org.vedruna.futurjob.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de entrada y salida de la habilidad. Evita exponer la entidad JPA directamente y valida los
 * datos recibidos con Hibernate Validator.
 */
@Data
public class SkillDto {

  /** Identificador de la habilidad. Solo se devuelve; se ignora al crear o editar. */
  private Integer skillId;

  /** Nombre de la habilidad (obligatorio, máximo 100 caracteres). */
  @NotBlank
  @Size(max = 100)
  private String name;
}
