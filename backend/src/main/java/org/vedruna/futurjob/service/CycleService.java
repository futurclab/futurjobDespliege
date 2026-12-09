package org.vedruna.futurjob.service;

import java.util.List;
import org.vedruna.futurjob.persistance.model.CycleEntity;

/** Lógica de negocio de los ciclos formativos. */
public interface CycleService {

  /**
   * Devuelve todos los ciclos.
   *
   * @return lista de ciclos (vacía si no hay ninguno).
   */
  List<CycleEntity> getAllCycles();

  /**
   * Busca un ciclo por su id.
   *
   * @param id identificador del ciclo.
   * @return el ciclo encontrado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  CycleEntity getCycleById(Integer id);

  /**
   * Crea un ciclo nuevo asociado a una rama.
   *
   * @param cycle datos del ciclo.
   * @param branchId id de la rama a la que pertenece.
   * @return el ciclo guardado, con su id generado.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre ya
   *     existe.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si la rama no
   *     existe.
   */
  CycleEntity createCycle(CycleEntity cycle, Integer branchId);

  /**
   * Edita un ciclo completo.
   *
   * @param id identificador del ciclo a editar.
   * @param cycle nuevos datos del ciclo.
   * @param branchId id de la rama a la que pertenecerá.
   * @return el ciclo actualizado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si el ciclo o la
   *     rama no existen.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre ya
   *     lo usa otro ciclo.
   */
  CycleEntity updateCycle(Integer id, CycleEntity cycle, Integer branchId);

  /**
   * Borra un ciclo.
   *
   * @param id identificador del ciclo a borrar.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  void deleteCycle(Integer id);
}
