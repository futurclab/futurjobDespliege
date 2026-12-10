package org.vedruna.futurjob.controller.converter;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.vedruna.futurjob.controller.dto.CycleDto;
import org.vedruna.futurjob.persistance.model.CycleEntity;

/**
 * Convierte entre {@link CycleEntity} y {@link CycleDto}. La rama no se convierte aquí: el servicio
 * la busca por el {@code branchId} del DTO.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CycleConverter {

  /**
   * Convierte una entidad en su DTO, tomando el id de la rama.
   *
   * @param entity entidad a convertir.
   * @return DTO equivalente.
   */
  @Mapping(source = "branch.branchId", target = "branchId")
  CycleDto toDto(CycleEntity entity);

  /**
   * Convierte una lista de entidades en una lista de DTOs.
   *
   * @param entities entidades a convertir.
   * @return lista de DTOs.
   */
  List<CycleDto> toDtoList(List<CycleEntity> entities);

  /**
   * Convierte un DTO en entidad, ignorando el id y la rama (el servicio la asigna).
   *
   * @param dto DTO recibido en la petición.
   * @return entidad sin id ni rama.
   */
  @Mapping(target = "cycleId", ignore = true)
  @Mapping(target = "branch", ignore = true)
  CycleEntity toEntity(CycleDto dto);
}
