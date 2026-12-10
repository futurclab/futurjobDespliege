package org.vedruna.futurjob.controller.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

/**
 * DTO de entrada y salida de una oferta. Las relaciones viajan solo como ids, de modo que nunca se
 * exponen entidades completas (ni la contraseña de un usuario).
 */
@Data
public class OfferDto {

  /** Identificador. Solo se devuelve; se ignora al crear o editar. */
  private Integer offerId;

  /** Título de la oferta (obligatorio, máximo 255 caracteres). */
  @NotBlank
  @Size(max = 255)
  private String title;

  /** Descripción de la oferta (obligatoria). */
  @NotBlank private String description;

  /** Tareas que realizará el estudiante (obligatorio). */
  @NotBlank private String tasks;

  /** Requisitos para optar a la oferta (obligatorio). */
  @NotBlank private String requirements;

  /** Ciudad de la oferta (obligatoria, máximo 255 caracteres). */
  @NotBlank
  @Size(max = 255)
  private String city;

  /** Indica si las prácticas son remuneradas (obligatorio). */
  @NotNull private Boolean paid;

  /** Fecha de publicación de la oferta (obligatoria). */
  @NotNull private LocalDate publicationDate;

  /** Horario de las prácticas (obligatorio, máximo 50 caracteres). */
  @NotBlank
  @Size(max = 50)
  private String schedule;

  /** Estado de la oferta (obligatorio, máximo 255 caracteres). */
  @NotBlank
  @Size(max = 255)
  private String status;

  /** Estado de moderación de la oferta (obligatorio, máximo 255 caracteres). */
  @NotBlank
  @Size(max = 255)
  private String moderationStatus;

  /** Salario mensual (opcional, máximo 6 enteros y 2 decimales). */
  @DecimalMin("0.0")
  @Digits(integer = 6, fraction = 2)
  private BigDecimal salary;

  /** Id de la rama a la que pertenece la oferta (obligatorio, debe existir). */
  @NotNull private Integer branchId;

  /** Id de la empresa que publica la oferta (obligatorio, debe existir). */
  @NotNull private Integer companyId;
}
