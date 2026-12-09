package org.vedruna.futurjob.service;

import java.util.List;
import org.vedruna.futurjob.persistance.model.RolEntity;

/** Lógica de negocio de roles. */
public interface RolService {

  /**
   * Devuelve todos los roles.
   *
   * @return lista de roles (vacía si no hay ninguno).
   */
  List<RolEntity> getAllRoles();

  /**
   * Busca un rol por su id.
   *
   * @param id identificador del rol.
   * @return el rol encontrado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  RolEntity getRolById(Integer id);

  /**
   * Crea un rol nuevo.
   *
   * @param rol datos del rol.
   * @return el rol guardado, con su id generado.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre ya
   *     existe.
   */
  RolEntity createRol(RolEntity rol);

  /**
   * Edita un rol completo.
   *
   * @param id identificador del rol a editar.
   * @param rol nuevos datos del rol.
   * @return el rol actualizado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre ya
   *     lo usa otro registro.
   */
  RolEntity updateRol(Integer id, RolEntity rol);

  /**
   * Borra un rol.
   *
   * @param id identificador del rol a borrar.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  void deleteRol(Integer id);
}
