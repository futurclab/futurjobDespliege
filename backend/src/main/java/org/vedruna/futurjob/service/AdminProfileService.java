package org.vedruna.futurjob.service;

import java.util.List;
import org.vedruna.futurjob.persistance.model.AdminProfileEntity;

/** Lógica de negocio de perfiles de administrador. */
public interface AdminProfileService {

  /**
   * Devuelve todos los registros.
   *
   * @return lista de registros (vacía si no hay ninguno).
   */
  List<AdminProfileEntity> getAllAdminProfiles();

  /**
   * Busca un registro por su id.
   *
   * @param id identificador del registro.
   * @return el registro encontrado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  AdminProfileEntity getAdminProfileById(Integer id);

  /**
   * Crea un registro nuevo asociado a sus relaciones.
   *
   * @param adminProfile datos del registro.
   * @param userId id de el usuario al que pertenece el perfil.
   * @return el registro guardado, con su id generado.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si ya existe un
   *     registro equivalente.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si alguna relación
   *     no existe.
   */
  AdminProfileEntity createAdminProfile(AdminProfileEntity adminProfile, Integer userId);

  /**
   * Edita un registro completo.
   *
   * @param id identificador del registro a editar.
   * @param adminProfile nuevos datos del registro.
   * @param userId id de el usuario al que pertenece el perfil.
   * @return el registro actualizado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si el registro o
   *     alguna relación no existen.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si ya existe otro
   *     registro equivalente.
   */
  AdminProfileEntity updateAdminProfile(
      Integer id, AdminProfileEntity adminProfile, Integer userId);

  /**
   * Borra un registro.
   *
   * @param id identificador del registro a borrar.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  void deleteAdminProfile(Integer id);
}
