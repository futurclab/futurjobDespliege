package org.vedruna.futurjob.controller.converter;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.vedruna.futurjob.controller.dto.CenterDto;
import org.vedruna.futurjob.persistance.model.CenterEntity;

/**
 * Convierte entre {@link CenterEntity} y {@link CenterDto}. MapStruct genera la implementación en
 * tiempo de compilación y la registra como bean de Spring.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CenterConverter {

  /**
   * Convierte una entidad en su DTO.
   *
   * @param entity entidad a convertir.
   * @return DTO equivalente.
   */
  CenterDto toDto(CenterEntity entity);

  /**
   * Convierte una lista de entidades en una lista de DTOs.
   *
   * @param entities entidades a convertir.
   * @return lista de DTOs.
   */
  List<CenterDto> toDtoList(List<CenterEntity> entities);

  /**
   * Convierte un DTO en entidad, ignorando el id (lo genera la base de datos).
   *
   * @param dto DTO recibido en la petición.
   * @return entidad sin id.
   */
  @Mapping(target = "centerId", ignore = true)
  CenterEntity toEntity(CenterDto dto);
}
