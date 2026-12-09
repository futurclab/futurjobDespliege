package org.vedruna.futurjob.controller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de entrada y salida de un centro educativo. Evita exponer la entidad JPA directamente y
 * valida los datos recibidos con Hibernate Validator.
 */
@Data
public class CenterDto {

  /** Identificador del centro. Solo se devuelve; se ignora al crear o editar. */
  private Integer centerId;

  /** Nombre del centro (obligatorio, máximo 100 caracteres). */
  @NotBlank
  @Size(max = 100)
  private String name;

  /** Ciudad del centro (obligatoria, máximo 100 caracteres). */
  @NotBlank
  @Size(max = 100)
  private String city;

  /** Email de contacto del centro (obligatorio y con formato válido). */
  @NotBlank
  @Email
  @Size(max = 150)
  private String contactEmail;
}
