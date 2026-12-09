package org.vedruna.futurjob.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de entrada y salida de un ciclo formativo. En lugar de la entidad {@code Branch} completa,
 * solo lleva el id de la rama a la que pertenece.
 */
@Data
public class CycleDto {

  /** Identificador del ciclo. Solo se devuelve; se ignora al crear o editar. */
  private Integer cycleId;

  /** Nombre del ciclo (obligatorio, máximo 150 caracteres). */
  @NotBlank
  @Size(max = 150)
  private String name;

  /** Id de la rama a la que pertenece el ciclo (obligatorio, debe existir). */
  @NotNull private Integer branchId;
}
