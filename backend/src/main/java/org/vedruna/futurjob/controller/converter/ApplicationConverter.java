package org.vedruna.futurjob.controller.converter;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.vedruna.futurjob.controller.dto.ApplicationDto;
import org.vedruna.futurjob.persistance.model.ApplicationEntity;

/**
 * Convierte entre {@link ApplicationEntity} y {@link ApplicationDto}. Las relaciones se convierten
 * a ids; en el sentido contrario las asigna el servicio, que las busca en base de datos.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ApplicationConverter {

  /**
   * Convierte una entidad en su DTO, sustituyendo las relaciones por sus ids.
   *
   * @param entity entidad a convertir.
   * @return DTO equivalente.
   */
  @Mapping(source = "offer.offerId", target = "offerId")
  @Mapping(source = "student.studentProfileId", target = "studentId")
  ApplicationDto toDto(ApplicationEntity entity);

  /**
   * Convierte una lista de entidades en una lista de DTOs.
   *
   * @param entities entidades a convertir.
   * @return lista de DTOs.
   */
  List<ApplicationDto> toDtoList(List<ApplicationEntity> entities);

  /**
   * Convierte un DTO en entidad, ignorando el id y las relaciones (las asigna el servicio).
   *
   * @param dto DTO recibido en la petición.
   * @return entidad sin id ni relaciones.
   */
  @Mapping(target = "applicationId", ignore = true)
  @Mapping(target = "offer", ignore = true)
  @Mapping(target = "student", ignore = true)
  ApplicationEntity toEntity(ApplicationDto dto);
}
