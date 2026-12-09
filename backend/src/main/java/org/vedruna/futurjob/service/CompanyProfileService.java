package org.vedruna.futurjob.service;

import java.util.List;
import org.vedruna.futurjob.persistance.model.CompanyProfileEntity;

/** Lógica de negocio de los perfiles de empresa. */
public interface CompanyProfileService {

  /**
   * Devuelve todos los perfiles de empresa.
   *
   * @return lista de perfiles (vacía si no hay ninguno).
   */
  List<CompanyProfileEntity> getAllCompanyProfiles();

  /**
   * Busca un perfil de empresa por su id.
   *
   * @param id identificador del perfil.
   * @return el perfil encontrado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  CompanyProfileEntity getCompanyProfileById(Integer id);

  /**
   * Crea un perfil de empresa asociado a un usuario.
   *
   * @param profile datos del perfil.
   * @param userId id del usuario propietario.
   * @return el perfil guardado, con su id generado.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre, el
   *     CIF, el sitio web, el teléfono o el usuario ya están en uso.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si el usuario no
   *     existe.
   */
  CompanyProfileEntity createCompanyProfile(CompanyProfileEntity profile, Integer userId);

  /**
   * Edita un perfil de empresa completo.
   *
   * @param id identificador del perfil a editar.
   * @param profile nuevos datos del perfil.
   * @param userId id del usuario propietario.
   * @return el perfil actualizado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si el perfil o el
   *     usuario no existen.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre, el
   *     CIF, el sitio web, el teléfono o el usuario ya los usa otro perfil.
   */
  CompanyProfileEntity updateCompanyProfile(
      Integer id, CompanyProfileEntity profile, Integer userId);

  /**
   * Borra un perfil de empresa.
   *
   * @param id identificador del perfil a borrar.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  void deleteCompanyProfile(Integer id);
}
