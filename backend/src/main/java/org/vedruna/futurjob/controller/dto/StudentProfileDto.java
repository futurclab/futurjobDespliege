package org.vedruna.futurjob.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;
import lombok.Data;

/**
 * DTO de entrada y salida de un perfil de estudiante. Las relaciones (usuario, ciclo, centro y
 * habilidades) viajan solo como ids, de modo que nunca se expone la entidad {@code User} ni su
 * contraseña.
 */
@Data
public class StudentProfileDto {

  /** Identificador del perfil. Solo se devuelve; se ignora al crear o editar. */
  private Integer studentProfileId;

  /** Nombre del estudiante (obligatorio, máximo 255 caracteres). */
  @NotBlank
  @Size(max = 255)
  private String name;

  /** Apellidos del estudiante (obligatorio, máximo 255 caracteres). */
  @NotBlank
  @Size(max = 255)
  private String surname;

  /** Nombre o ruta del archivo del CV (obligatorio, máximo 200 caracteres). */
  @NotBlank
  @Size(max = 200)
  private String cvFile;

  /** Ciudad del estudiante (obligatoria, máximo 255 caracteres). */
  @NotBlank
  @Size(max = 255)
  private String city;

  /** Disponibilidad horaria (obligatoria, máximo 100 caracteres). */
  @NotBlank
  @Size(max = 100)
  private String availability;

  /** Texto de presentación del estudiante (obligatorio). */
  @NotBlank private String presentation;

  /** Id del usuario al que pertenece el perfil (obligatorio; un usuario solo tiene un perfil). */
  @NotNull private Integer userId;

  /** Id del ciclo formativo que cursa (obligatorio, debe existir). */
  @NotNull private Integer cycleId;

  /** Id del centro en el que estudia (obligatorio, debe existir). */
  @NotNull private Integer centerId;

  /** Ids de las habilidades del estudiante (opcional; todas deben existir). */
  private Set<Integer> skillIds = new HashSet<>();
}
