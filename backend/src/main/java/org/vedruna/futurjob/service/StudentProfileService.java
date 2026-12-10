package org.vedruna.futurjob.service;

import java.util.List;
import java.util.Set;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;

/** Lógica de negocio de los perfiles de estudiante. */
public interface StudentProfileService {

  /**
   * Devuelve todos los perfiles de estudiante.
   *
   * @return lista de perfiles (vacía si no hay ninguno).
   */
  List<StudentProfileEntity> getAllStudentProfiles();

  /**
   * Busca un perfil de estudiante por su id.
   *
   * @param id identificador del perfil.
   * @return el perfil encontrado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  StudentProfileEntity getStudentProfileById(Integer id);

  /**
   * Crea un perfil de estudiante asociado a un usuario, un ciclo, un centro y unas habilidades.
   *
   * @param profile datos del perfil.
   * @param userId id del usuario propietario.
   * @param cycleId id del ciclo que cursa.
   * @param centerId id del centro en el que estudia.
   * @param skillIds ids de las habilidades (puede ser {@code null} o vacío).
   * @return el perfil guardado, con su id generado.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el usuario ya
   *     tiene un perfil de estudiante.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si el usuario, el
   *     ciclo, el centro o alguna habilidad no existen.
   */
  StudentProfileEntity createStudentProfile(
      StudentProfileEntity profile,
      Integer userId,
      Integer cycleId,
      Integer centerId,
      Set<Integer> skillIds);

  /**
   * Edita un perfil de estudiante completo.
   *
   * @param id identificador del perfil a editar.
   * @param profile nuevos datos del perfil.
   * @param userId id del usuario propietario.
   * @param cycleId id del ciclo que cursa.
   * @param centerId id del centro en el que estudia.
   * @param skillIds ids de las habilidades (puede ser {@code null} o vacío).
   * @return el perfil actualizado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si el perfil, el
   *     usuario, el ciclo, el centro o alguna habilidad no existen.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el usuario ya
   *     tiene otro perfil de estudiante.
   */
  StudentProfileEntity updateStudentProfile(
      Integer id,
      StudentProfileEntity profile,
      Integer userId,
      Integer cycleId,
      Integer centerId,
      Set<Integer> skillIds);

  /**
   * Borra un perfil de estudiante.
   *
   * @param id identificador del perfil a borrar.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  void deleteStudentProfile(Integer id);
}
