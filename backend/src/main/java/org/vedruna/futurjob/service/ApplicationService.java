package org.vedruna.futurjob.service;

import java.util.List;
import org.vedruna.futurjob.persistance.model.ApplicationEntity;

/** Lógica de negocio de solicitudes. */
public interface ApplicationService {

  /**
   * Devuelve todos los registros.
   *
   * @return lista de registros (vacía si no hay ninguno).
   */
  List<ApplicationEntity> getAllApplications();

  /**
   * Busca un registro por su id.
   *
   * @param id identificador del registro.
   * @return el registro encontrado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  ApplicationEntity getApplicationById(Integer id);

  /**
   * Crea un registro nuevo asociado a sus relaciones.
   *
   * @param application datos del registro.
   * @param offerId id de la oferta a la que se postula.
   * @param studentId id de el estudiante que se postula.
   * @return el registro guardado, con su id generado.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si ya existe un
   *     registro equivalente.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si alguna relación
   *     no existe.
   */
  ApplicationEntity createApplication(
      ApplicationEntity application, Integer offerId, Integer studentId);

  /**
   * Edita un registro completo.
   *
   * @param id identificador del registro a editar.
   * @param application nuevos datos del registro.
   * @param offerId id de la oferta a la que se postula.
   * @param studentId id de el estudiante que se postula.
   * @return el registro actualizado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si el registro o
   *     alguna relación no existen.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si ya existe otro
   *     registro equivalente.
   */
  ApplicationEntity updateApplication(
      Integer id, ApplicationEntity application, Integer offerId, Integer studentId);

  /**
   * Borra un registro.
   *
   * @param id identificador del registro a borrar.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  void deleteApplication(Integer id);
}
