package org.vedruna.futurjob.controller.converter;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.vedruna.futurjob.controller.dto.AdminProfileDto;
import org.vedruna.futurjob.persistance.model.AdminProfileEntity;

/**
 * Convierte entre {@link AdminProfileEntity} y {@link AdminProfileDto}. Las relaciones se
 * convierten a ids; en el sentido contrario las asigna el servicio, que las busca en base de datos.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AdminProfileConverter {

  /**
   * Convierte una entidad en su DTO, sustituyendo las relaciones por sus ids.
   *
   * @param entity entidad a convertir.
   * @return DTO equivalente.
   */
  @Mapping(source = "user.userId", target = "userId")
  AdminProfileDto toDto(AdminProfileEntity entity);

  /**
   * Convierte una lista de entidades en una lista de DTOs.
   *
   * @param entities entidades a convertir.
   * @return lista de DTOs.
   */
  List<AdminProfileDto> toDtoList(List<AdminProfileEntity> entities);

  /**
   * Convierte un DTO en entidad, ignorando el id y las relaciones (las asigna el servicio).
   *
   * @param dto DTO recibido en la petición.
   * @return entidad sin id ni relaciones.
   */
  @Mapping(target = "adminProfileId", ignore = true)
  @Mapping(target = "user", ignore = true)
  AdminProfileEntity toEntity(AdminProfileDto dto);
}
