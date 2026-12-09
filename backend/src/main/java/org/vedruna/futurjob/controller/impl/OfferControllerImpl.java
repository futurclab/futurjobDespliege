package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.OfferController;
import org.vedruna.futurjob.controller.converter.OfferConverter;
import org.vedruna.futurjob.controller.dto.OfferDto;
import org.vedruna.futurjob.service.OfferService;

/**
 * Implementación de {@link OfferController}: convierte DTO a entidad y delega en el servicio,
 * pasándole los ids de las relaciones.
 */
@CrossOrigin
@RestController
@AllArgsConstructor
public class OfferControllerImpl implements OfferController {

  /** Servicio con la lógica de ofertas. */
  private final OfferService offerService;

  /** Converter entre entidad y DTO. */
  private final OfferConverter offerConverter;

  @Override
  public ResponseEntity<List<OfferDto>> getAll() {
    return ResponseEntity.ok(offerConverter.toDtoList(offerService.getAllOffers()));
  }

  @Override
  public ResponseEntity<OfferDto> getById(Integer id) {
    return ResponseEntity.ok(offerConverter.toDto(offerService.getOfferById(id)));
  }

  @Override
  public ResponseEntity<OfferDto> create(OfferDto dto) {
    OfferDto created =
        offerConverter.toDto(
            offerService.createOffer(
                offerConverter.toEntity(dto), dto.getBranchId(), dto.getCompanyId()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @Override
  public ResponseEntity<OfferDto> update(Integer id, OfferDto dto) {
    return ResponseEntity.ok(
        offerConverter.toDto(
            offerService.updateOffer(
                id, offerConverter.toEntity(dto), dto.getBranchId(), dto.getCompanyId())));
  }

  @Override
  public ResponseEntity<Void> delete(Integer id) {
    offerService.deleteOffer(id);
    return ResponseEntity.noContent().build();
  }
}
