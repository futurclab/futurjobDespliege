package org.vedruna.futurjob.service;

import java.util.List;
import org.vedruna.futurjob.persistance.model.CenterEntity;

/** Lógica de negocio de los centros educativos. */
public interface CenterService {

  /**
   * Devuelve todos los centros.
   *
   * @return lista de centros (vacía si no hay ninguno).
   */
  List<CenterEntity> getAllCenters();

  /**
   * Busca un centro por su id.
   *
   * @param id identificador del centro.
   * @return el centro encontrado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  CenterEntity getCenterById(Integer id);

  /**
   * Crea un centro nuevo.
   *
   * @param center datos del centro.
   * @return el centro guardado, con su id generado.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre ya
   *     existe.
   */
  CenterEntity createCenter(CenterEntity center);

  /**
   * Edita un centro completo.
   *
   * @param id identificador del centro a editar.
   * @param center nuevos datos del centro.
   * @return el centro actualizado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre ya
   *     lo usa otro centro.
   */
  CenterEntity updateCenter(Integer id, CenterEntity center);

  /**
   * Borra un centro.
   *
   * @param id identificador del centro a borrar.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  void deleteCenter(Integer id);
}
