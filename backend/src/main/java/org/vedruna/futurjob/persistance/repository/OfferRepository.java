package org.vedruna.futurjob.persistance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.futurjob.persistance.model.OfferEntity;

/** Repositorio de acceso a datos de la entidad {@link OfferEntity}. */
@Repository
public interface OfferRepository extends JpaRepository<OfferEntity, Integer> {}
