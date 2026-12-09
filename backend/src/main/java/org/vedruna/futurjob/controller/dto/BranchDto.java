package org.vedruna.futurjob.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de entrada y salida de la rama. Evita exponer la entidad JPA directamente y valida los datos
 * recibidos con Hibernate Validator.
 */
@Data
public class BranchDto {

  /** Identificador de la rama. Solo se devuelve; se ignora al crear o editar. */
  private Integer branchId;

  /** Nombre de la rama (obligatorio, máximo 100 caracteres). */
  @NotBlank
  @Size(max = 100)
  private String name;
}
