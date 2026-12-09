package org.vedruna.futurjob.controller.converter;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.vedruna.futurjob.controller.dto.StudentProfileDto;
import org.vedruna.futurjob.persistance.model.SkillEntity;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;

/**
 * Convierte entre {@link StudentProfileEntity} y {@link StudentProfileDto}. Las relaciones se
 * convierten a ids; en el sentido contrario las asigna el servicio, que las busca en base de datos.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StudentProfileConverter {

  /**
   * Convierte una entidad en su DTO, sustituyendo las relaciones por sus ids.
   *
   * @param entity entidad a convertir.
   * @return DTO equivalente.
   */
  @Mapping(source = "user.userId", target = "userId")
  @Mapping(source = "cycle.cycleId", target = "cycleId")
  @Mapping(source = "center.centerId", target = "centerId")
  @Mapping(source = "skills", target = "skillIds")
  StudentProfileDto toDto(StudentProfileEntity entity);

  /**
   * Convierte una lista de entidades en una lista de DTOs.
   *
   * @param entities entidades a convertir.
   * @return lista de DTOs.
   */
  List<StudentProfileDto> toDtoList(List<StudentProfileEntity> entities);

  /**
   * Convierte un DTO en entidad, ignorando el id y las relaciones (las asigna el servicio).
   *
   * @param dto DTO recibido en la petición.
   * @return entidad sin id ni relaciones.
   */
  @Mapping(target = "studentProfileId", ignore = true)
  @Mapping(target = "user", ignore = true)
  @Mapping(target = "cycle", ignore = true)
  @Mapping(target = "center", ignore = true)
  @Mapping(target = "skills", ignore = true)
  StudentProfileEntity toEntity(StudentProfileDto dto);

  /**
   * Convierte una habilidad en su id. MapStruct lo usa para pasar de {@code Set<SkillEntity>} a
   * {@code Set<Integer>}.
   *
   * @param skill habilidad a convertir.
   * @return id de la habilidad, o {@code null} si la habilidad es nula.
   */
  default Integer skillToId(SkillEntity skill) {
    return skill == null ? null : skill.getSkillId();
  }
}
