package org.vedruna.futurjob.service.impl;

import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.CompanyProfileEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.persistance.repository.CompanyProfileRepository;
import org.vedruna.futurjob.persistance.repository.UserRepository;
import org.vedruna.futurjob.service.CompanyProfileService;

/**
 * Implementación de {@link CompanyProfileService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar los
 * repositorios.
 */
@Slf4j
@Service
@AllArgsConstructor
public class CompanyProfileServiceImpl implements CompanyProfileService {

  /** Repositorio de perfiles de empresa. */
  private final CompanyProfileRepository companyProfileRepository;

  /** Repositorio de usuarios, para comprobar que el usuario del perfil existe. */
  private final UserRepository userRepository;

  @Override
  public List<CompanyProfileEntity> getAllCompanyProfiles() {
    log.info("Listando todos los perfiles de empresa");
    return companyProfileRepository.findAll();
  }

  @Override
  public CompanyProfileEntity getCompanyProfileById(Integer id) {
    log.info("Buscando el perfil de empresa con id {}", id);
    return companyProfileRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Perfil de empresa", id));
  }

  @Override
  public CompanyProfileEntity createCompanyProfile(CompanyProfileEntity profile, Integer userId) {
    log.info("Creando el perfil de empresa '{}'", profile.getName());
    ensureUnique(profile, userId, null);
    profile.setUser(findUser(userId));
    return companyProfileRepository.save(profile);
  }

  @Override
  public CompanyProfileEntity updateCompanyProfile(
      Integer id, CompanyProfileEntity profile, Integer userId) {
    log.info("Editando el perfil de empresa con id {}", id);
    CompanyProfileEntity existing = getCompanyProfileById(id);
    ensureUnique(profile, userId, id);
    existing.setName(profile.getName());
    existing.setSector(profile.getSector());
    existing.setWebsite(profile.getWebsite());
    existing.setCity(profile.getCity());
    existing.setDescription(profile.getDescription());
    existing.setCif(profile.getCif());
    existing.setPhone(profile.getPhone());
    existing.setAddress(profile.getAddress());
    existing.setUser(findUser(userId));
    return companyProfileRepository.save(existing);
  }

  @Override
  public void deleteCompanyProfile(Integer id) {
    log.info("Borrando el perfil de empresa con id {}", id);
    companyProfileRepository.delete(getCompanyProfileById(id));
  }

  /**
   * Comprueba que el nombre, el CIF, el sitio web, el teléfono y el usuario no los use ya otro
   * perfil.
   *
   * @param profile perfil con los datos a comprobar.
   * @param userId id del usuario propietario.
   * @param currentId id del perfil que se está editando, o {@code null} si se está creando.
   * @throws DuplicateResourceException si alguno de los valores ya está en uso.
   */
  private void ensureUnique(CompanyProfileEntity profile, Integer userId, Integer currentId) {
    checkNotTaken(
        "nombre",
        profile.getName(),
        companyProfileRepository.findByName(profile.getName()),
        currentId);
    checkNotTaken(
        "CIF", profile.getCif(), companyProfileRepository.findByCif(profile.getCif()), currentId);
    checkNotTaken(
        "sitio web",
        profile.getWebsite(),
        companyProfileRepository.findByWebsite(profile.getWebsite()),
        currentId);
    checkNotTaken(
        "teléfono",
        profile.getPhone(),
        companyProfileRepository.findByPhone(profile.getPhone()),
        currentId);
    checkNotTaken(
        "usuario",
        String.valueOf(userId),
        companyProfileRepository.findByUserUserId(userId),
        currentId);
  }

  /**
   * Lanza una excepción si el perfil encontrado es distinto del que se está editando.
   *
   * @param field nombre del campo que se comprueba (para el mensaje).
   * @param value valor que se comprueba (para el mensaje).
   * @param found perfil que ya usa ese valor, si existe.
   * @param currentId id del perfil que se está editando, o {@code null} si se está creando.
   * @throws DuplicateResourceException si otro perfil ya usa el valor.
   */
  private void checkNotTaken(
      String field, String value, Optional<CompanyProfileEntity> found, Integer currentId) {
    found
        .filter(other -> !other.getCompanyProfileId().equals(currentId))
        .ifPresent(
            other -> {
              throw new DuplicateResourceException("Perfil de empresa", field, value);
            });
  }

  /**
   * Busca un usuario por id.
   *
   * @param userId id del usuario.
   * @return el usuario encontrado.
   * @throws ResourceNotFoundException si el usuario no existe.
   */
  private UserEntity findUser(Integer userId) {
    return userRepository
        .findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException("Usuario", userId));
  }
}
