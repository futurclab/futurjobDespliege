package org.vedruna.futurjob.service.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.AdminProfileEntity;
import org.vedruna.futurjob.persistance.repository.AdminProfileRepository;
import org.vedruna.futurjob.persistance.repository.UserRepository;
import org.vedruna.futurjob.service.AdminProfileService;

/**
 * Implementación de {@link AdminProfileService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar los
 * repositorios.
 */
@Slf4j
@Service
@AllArgsConstructor
public class AdminProfileServiceImpl implements AdminProfileService {

  /** Repositorio de perfiles de administrador. */
  private final AdminProfileRepository adminProfileRepository;

  /** Repositorio para comprobar que existe el usuario al que pertenece el perfil. */
  private final UserRepository userRepository;

  @Override
  public List<AdminProfileEntity> getAllAdminProfiles() {
    log.info("Listando todos los registros de perfiles de administrador");
    return adminProfileRepository.findAll();
  }

  @Override
  public AdminProfileEntity getAdminProfileById(Integer id) {
    log.info("Buscando un perfil de administrador con id {}", id);
    return adminProfileRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Perfil de administrador", id));
  }

  @Override
  public AdminProfileEntity createAdminProfile(AdminProfileEntity adminProfile, Integer userId) {
    log.info("Creando un perfil de administrador");
    ensureNoOtherProfile(userId, null);
    assignRelations(adminProfile, userId);
    return adminProfileRepository.save(adminProfile);
  }

  @Override
  public AdminProfileEntity updateAdminProfile(
      Integer id, AdminProfileEntity adminProfile, Integer userId) {
    log.info("Editando un perfil de administrador con id {}", id);
    AdminProfileEntity existing = getAdminProfileById(id);
    ensureNoOtherProfile(userId, id);
    existing.setName(adminProfile.getName());
    existing.setSurname(adminProfile.getSurname());
    assignRelations(existing, userId);
    return adminProfileRepository.save(existing);
  }

  @Override
  public void deleteAdminProfile(Integer id) {
    log.info("Borrando un perfil de administrador con id {}", id);
    adminProfileRepository.delete(getAdminProfileById(id));
  }

  /**
   * Comprueba que el usuario no tenga ya otro perfil distinto del que se edita.
   *
   * @param userId id del usuario a comprobar.
   * @param currentId id del perfil que se está editando, o {@code null} si se está creando.
   * @throws DuplicateResourceException si el usuario ya tiene otro perfil.
   */
  private void ensureNoOtherProfile(Integer userId, Integer currentId) {
    adminProfileRepository
        .findByUserUserId(userId)
        .filter(found -> !found.getAdminProfileId().equals(currentId))
        .ifPresent(
            found -> {
              throw new DuplicateResourceException(
                  "Perfil de administrador", "usuario", String.valueOf(userId));
            });
  }

  /**
   * Busca las relaciones por id y las asigna al registro.
   *
   * @param adminProfile registro al que se asignan las relaciones.
   * @param userId id de el usuario al que pertenece el perfil.
   * @throws ResourceNotFoundException si alguna de las relaciones no existe.
   */
  private void assignRelations(AdminProfileEntity adminProfile, Integer userId) {
    adminProfile.setUser(
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario", userId)));
  }
}
