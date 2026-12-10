package org.vedruna.futurjob.service;

import java.util.List;
import org.vedruna.futurjob.persistance.model.SkillEntity;

/** Lógica de negocio de habilidades. */
public interface SkillService {

  /**
   * Devuelve todas las habilidades.
   *
   * @return lista de habilidades (vacía si no hay ninguno).
   */
  List<SkillEntity> getAllSkills();

  /**
   * Busca una habilidad por su id.
   *
   * @param id identificador de la habilidad.
   * @return la habilidad encontrada.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  SkillEntity getSkillById(Integer id);

  /**
   * Crea una habilidad nueva.
   *
   * @param skill datos de la habilidad.
   * @return la habilidad guardada, con su id generado.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre ya
   *     existe.
   */
  SkillEntity createSkill(SkillEntity skill);

  /**
   * Edita una habilidad completo.
   *
   * @param id identificador de la habilidad a editar.
   * @param skill nuevos datos de la habilidad.
   * @return la habilidad actualizada.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre ya
   *     lo usa otro registro.
   */
  SkillEntity updateSkill(Integer id, SkillEntity skill);

  /**
   * Borra una habilidad.
   *
   * @param id identificador de la habilidad a borrar.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  void deleteSkill(Integer id);
}
