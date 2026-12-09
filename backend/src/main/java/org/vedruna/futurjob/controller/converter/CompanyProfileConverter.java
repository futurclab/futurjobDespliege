package org.vedruna.futurjob.controller.converter;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.vedruna.futurjob.controller.dto.CompanyProfileDto;
import org.vedruna.futurjob.persistance.model.CompanyProfileEntity;

/**
 * Convierte entre {@link CompanyProfileEntity} y {@link CompanyProfileDto}. El usuario se convierte
 * a su id; en el sentido contrario lo asigna el servicio, que lo busca en base de datos.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CompanyProfileConverter {

  /**
   * Convierte una entidad en su DTO, sustituyendo el usuario por su id.
   *
   * @param entity entidad a convertir.
   * @return DTO equivalente.
   */
  @Mapping(source = "user.userId", target = "userId")
  CompanyProfileDto toDto(CompanyProfileEntity entity);

  /**
   * Convierte una lista de entidades en una lista de DTOs.
   *
   * @param entities entidades a convertir.
   * @return lista de DTOs.
   */
  List<CompanyProfileDto> toDtoList(List<CompanyProfileEntity> entities);

  /**
   * Convierte un DTO en entidad, ignorando el id y el usuario (los asigna el servicio).
   *
   * @param dto DTO recibido en la petición.
   * @return entidad sin id ni usuario.
   */
  @Mapping(target = "companyProfileId", ignore = true)
  @Mapping(target = "user", ignore = true)
  CompanyProfileEntity toEntity(CompanyProfileDto dto);
}
