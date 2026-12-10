package org.vedruna.futurjob.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de entrada y salida del rol. Evita exponer la entidad JPA directamente y valida los datos
 * recibidos con Hibernate Validator.
 */
@Data
public class RolDto {

  /** Identificador del rol. Solo se devuelve; se ignora al crear o editar. */
  private Integer rolId;

  /** Nombre del rol (obligatorio, máximo 45 caracteres). */
  @NotBlank
  @Size(max = 45)
  private String rolName;
}
