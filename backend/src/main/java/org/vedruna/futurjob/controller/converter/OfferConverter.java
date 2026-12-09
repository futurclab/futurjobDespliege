package org.vedruna.futurjob.controller.converter;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.vedruna.futurjob.controller.dto.OfferDto;
import org.vedruna.futurjob.persistance.model.OfferEntity;

/**
 * Convierte entre {@link OfferEntity} y {@link OfferDto}. Las relaciones se convierten a ids; en el
 * sentido contrario las asigna el servicio, que las busca en base de datos.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OfferConverter {

  /**
   * Convierte una entidad en su DTO, sustituyendo las relaciones por sus ids.
   *
   * @param entity entidad a convertir.
   * @return DTO equivalente.
   */
  @Mapping(source = "branch.branchId", target = "branchId")
  @Mapping(source = "company.companyProfileId", target = "companyId")
  OfferDto toDto(OfferEntity entity);

  /**
   * Convierte una lista de entidades en una lista de DTOs.
   *
   * @param entities entidades a convertir.
   * @return lista de DTOs.
   */
  List<OfferDto> toDtoList(List<OfferEntity> entities);

  /**
   * Convierte un DTO en entidad, ignorando el id y las relaciones (las asigna el servicio).
   *
   * @param dto DTO recibido en la petición.
   * @return entidad sin id ni relaciones.
   */
  @Mapping(target = "offerId", ignore = true)
  @Mapping(target = "branch", ignore = true)
  @Mapping(target = "company", ignore = true)
  OfferEntity toEntity(OfferDto dto);
}
