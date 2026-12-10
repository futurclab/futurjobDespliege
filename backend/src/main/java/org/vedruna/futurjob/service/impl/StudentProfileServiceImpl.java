package org.vedruna.futurjob.service.impl;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.SkillEntity;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;
import org.vedruna.futurjob.persistance.repository.CenterRepository;
import org.vedruna.futurjob.persistance.repository.CycleRepository;
import org.vedruna.futurjob.persistance.repository.SkillRepository;
import org.vedruna.futurjob.persistance.repository.StudentProfileRepository;
import org.vedruna.futurjob.persistance.repository.UserRepository;
import org.vedruna.futurjob.service.StudentProfileService;

/**
 * Implementación de {@link StudentProfileService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar los
 * repositorios.
 */
@Slf4j
@Service
@AllArgsConstructor
public class StudentProfileServiceImpl implements StudentProfileService {

  /** Repositorio de perfiles de estudiante. */
  private final StudentProfileRepository studentProfileRepository;

  /** Repositorio de usuarios, para comprobar que el usuario del perfil existe. */
  private final UserRepository userRepository;

  /** Repositorio de ciclos, para comprobar que el ciclo del perfil existe. */
  private final CycleRepository cycleRepository;

  /** Repositorio de centros, para comprobar que el centro del perfil existe. */
  private final CenterRepository centerRepository;

  /** Repositorio de habilidades, para comprobar que las habilidades del perfil existen. */
  private final SkillRepository skillRepository;

  @Override
  public List<StudentProfileEntity> getAllStudentProfiles() {
    log.info("Listando todos los perfiles de estudiante");
    return studentProfileRepository.findAll();
  }

  @Override
  public StudentProfileEntity getStudentProfileById(Integer id) {
    log.info("Buscando el perfil de estudiante con id {}", id);
    return studentProfileRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Perfil de estudiante", id));
  }

  @Override
  public StudentProfileEntity createStudentProfile(
      StudentProfileEntity profile,
      Integer userId,
      Integer cycleId,
      Integer centerId,
      Set<Integer> skillIds) {
    log.info("Creando el perfil de estudiante para el usuario {}", userId);
    ensureUserHasNoOtherProfile(userId, null);
    assignRelations(profile, userId, cycleId, centerId, skillIds);
    return studentProfileRepository.save(profile);
  }

  @Override
  public StudentProfileEntity updateStudentProfile(
      Integer id,
      StudentProfileEntity profile,
      Integer userId,
      Integer cycleId,
      Integer centerId,
      Set<Integer> skillIds) {
    log.info("Editando el perfil de estudiante con id {}", id);
    StudentProfileEntity existing = getStudentProfileById(id);
    ensureUserHasNoOtherProfile(userId, id);
    existing.setName(profile.getName());
    existing.setSurname(profile.getSurname());
    existing.setCvFile(profile.getCvFile());
    existing.setCity(profile.getCity());
    existing.setAvailability(profile.getAvailability());
    existing.setPresentation(profile.getPresentation());
    assignRelations(existing, userId, cycleId, centerId, skillIds);
    return studentProfileRepository.save(existing);
  }

  @Override
  public void deleteStudentProfile(Integer id) {
    log.info("Borrando el perfil de estudiante con id {}", id);
    studentProfileRepository.delete(getStudentProfileById(id));
  }

  /**
   * Comprueba que el usuario no tenga ya otro perfil de estudiante distinto del que se edita.
   *
   * @param userId id del usuario a comprobar.
   * @param currentId id del perfil que se está editando, o {@code null} si se está creando.
   * @throws DuplicateResourceException si el usuario ya tiene otro perfil.
   */
  private void ensureUserHasNoOtherProfile(Integer userId, Integer currentId) {
    studentProfileRepository
        .findByUserUserId(userId)
        .filter(found -> !found.getStudentProfileId().equals(currentId))
        .ifPresent(
            found -> {
              throw new DuplicateResourceException(
                  "Perfil de estudiante", "usuario", String.valueOf(userId));
            });
  }

  /**
   * Busca el usuario, el ciclo, el centro y las habilidades por id y los asigna al perfil.
   *
   * @param profile perfil al que se asignan las relaciones.
   * @param userId id del usuario.
   * @param cycleId id del ciclo.
   * @param centerId id del centro.
   * @param skillIds ids de las habilidades (puede ser {@code null} o vacío).
   * @throws ResourceNotFoundException si alguno de los elementos no existe.
   */
  private void assignRelations(
      StudentProfileEntity profile,
      Integer userId,
      Integer cycleId,
      Integer centerId,
      Set<Integer> skillIds) {
    profile.setUser(
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario", userId)));
    profile.setCycle(
        cycleRepository
            .findById(cycleId)
            .orElseThrow(() -> new ResourceNotFoundException("Ciclo", cycleId)));
    profile.setCenter(
        centerRepository
            .findById(centerId)
            .orElseThrow(() -> new ResourceNotFoundException("Centro", centerId)));
    profile.setSkills(findSkills(skillIds));
  }

  /**
   * Busca las habilidades por id y comprueba que existan todas.
   *
   * @param skillIds ids de las habilidades (puede ser {@code null} o vacío).
   * @return conjunto de habilidades encontradas (vacío si no se indicó ninguna).
   * @throws ResourceNotFoundException si alguna de las habilidades no existe.
   */
  private Set<SkillEntity> findSkills(Set<Integer> skillIds) {
    if (skillIds == null || skillIds.isEmpty()) {
      return new HashSet<>();
    }
    List<SkillEntity> found = skillRepository.findAllById(skillIds);
    if (found.size() != skillIds.size()) {
      throw new ResourceNotFoundException(
          "Alguna de las habilidades indicadas no existe: " + skillIds);
    }
    return new HashSet<>(found);
  }
}
