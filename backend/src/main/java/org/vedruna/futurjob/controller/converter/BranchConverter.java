package org.vedruna.futurjob.controller.converter;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.vedruna.futurjob.controller.dto.BranchDto;
import org.vedruna.futurjob.persistance.model.BranchEntity;

/**
 * Convierte entre {@link BranchEntity} y {@link BranchDto}. MapStruct genera la implementación en
 * tiempo de compilación y la registra como bean de Spring.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BranchConverter {

  /**
   * Convierte una entidad en su DTO.
   *
   * @param entity entidad a convertir.
   * @return DTO equivalente.
   */
  BranchDto toDto(BranchEntity entity);

  /**
   * Convierte una lista de entidades en una lista de DTOs.
   *
   * @param entities entidades a convertir.
   * @return lista de DTOs.
   */
  List<BranchDto> toDtoList(List<BranchEntity> entities);

  /**
   * Convierte un DTO en entidad, ignorando el id (lo genera la base de datos).
   *
   * @param dto DTO recibido en la petición.
   * @return entidad sin id.
   */
  @Mapping(target = "branchId", ignore = true)
  BranchEntity toEntity(BranchDto dto);
}
