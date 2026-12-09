package org.vedruna.futurjob.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de entrada y salida de un perfil de administrador. Las relaciones viajan solo como ids, de
 * modo que nunca se exponen entidades completas (ni la contraseña de un usuario).
 */
@Data
public class AdminProfileDto {

  /** Identificador. Solo se devuelve; se ignora al crear o editar. */
  private Integer adminProfileId;

  /** Nombre del administrador (obligatorio, máximo 255 caracteres). */
  @NotBlank
  @Size(max = 255)
  private String name;

  /** Apellidos del administrador (obligatorio, máximo 255 caracteres). */
  @NotBlank
  @Size(max = 255)
  private String surname;

  /** Id de el usuario al que pertenece el perfil (obligatorio, debe existir). */
  @NotNull private Integer userId;
}
