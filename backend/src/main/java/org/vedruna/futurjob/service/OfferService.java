package org.vedruna.futurjob.service;

import java.util.List;
import org.vedruna.futurjob.persistance.model.OfferEntity;

/** Lógica de negocio de ofertas. */
public interface OfferService {

  /**
   * Devuelve todos los registros.
   *
   * @return lista de registros (vacía si no hay ninguno).
   */
  List<OfferEntity> getAllOffers();

  /**
   * Busca un registro por su id.
   *
   * @param id identificador del registro.
   * @return el registro encontrado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  OfferEntity getOfferById(Integer id);

  /**
   * Crea un registro nuevo asociado a sus relaciones.
   *
   * @param offer datos del registro.
   * @param branchId id de la rama a la que pertenece la oferta.
   * @param companyId id de la empresa que publica la oferta.
   * @return el registro guardado, con su id generado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si alguna relación
   *     no existe.
   */
  OfferEntity createOffer(OfferEntity offer, Integer branchId, Integer companyId);

  /**
   * Edita un registro completo.
   *
   * @param id identificador del registro a editar.
   * @param offer nuevos datos del registro.
   * @param branchId id de la rama a la que pertenece la oferta.
   * @param companyId id de la empresa que publica la oferta.
   * @return el registro actualizado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si el registro o
   *     alguna relación no existen.
   */
  OfferEntity updateOffer(Integer id, OfferEntity offer, Integer branchId, Integer companyId);

  /**
   * Borra un registro.
   *
   * @param id identificador del registro a borrar.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  void deleteOffer(Integer id);
}
