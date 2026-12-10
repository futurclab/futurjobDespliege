package org.vedruna.futurjob.service;

import java.util.List;
import org.vedruna.futurjob.persistance.model.BranchEntity;

/** Lógica de negocio de ramas. */
public interface BranchService {

  /**
   * Devuelve todas las ramas.
   *
   * @return lista de ramas (vacía si no hay ninguno).
   */
  List<BranchEntity> getAllBranches();

  /**
   * Busca una rama por su id.
   *
   * @param id identificador de la rama.
   * @return la rama encontrada.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  BranchEntity getBranchById(Integer id);

  /**
   * Crea una rama nueva.
   *
   * @param branch datos de la rama.
   * @return la rama guardada, con su id generado.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre ya
   *     existe.
   */
  BranchEntity createBranch(BranchEntity branch);

  /**
   * Edita una rama completo.
   *
   * @param id identificador de la rama a editar.
   * @param branch nuevos datos de la rama.
   * @return la rama actualizada.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si el nombre ya
   *     lo usa otro registro.
   */
  BranchEntity updateBranch(Integer id, BranchEntity branch);

  /**
   * Borra una rama.
   *
   * @param id
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException
   */
  void deleteBranch(Integer id);
}
