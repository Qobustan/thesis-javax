package de.hhu.javax.gameofadvistors.application.service;

import de.hhu.javax.gameofadvistors.application.ports.out.AdministratorRepository;
import de.hhu.javax.gameofadvistors.domain.model.administrator.AdministratorView;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for Administrator use cases in the Onion Architecture. This service
 * orchestrates administrator-related operations.
 */
@Service
public class AdministratorApplicationService {

  private final AdministratorRepository administratorRepository;

  public AdministratorApplicationService(AdministratorRepository administratorRepository) {
    this.administratorRepository = administratorRepository;
  }

  @Transactional(readOnly = true)
  public Map<String, AdministratorView> getAdministratoren() {
    return administratorRepository.getAdministratoren();
  }

  @Transactional(readOnly = true)
  public Optional<AdministratorView> findByKey(String key) {
    return administratorRepository.findByKey(key);
  }

  @Transactional(readOnly = true)
  public Optional<AdministratorView> findByLogin(String login) {
    return administratorRepository.findByLogin(login);
  }

  @Transactional(readOnly = true)
  public Optional<AdministratorView> findById(long id) {
    return administratorRepository.findById(id);
  }

  @Transactional(readOnly = true)
  public boolean existiertMitLogin(String login) {
    return administratorRepository.existiertMitLogin(login);
  }

  @Transactional(readOnly = true)
  public boolean existiertMitId(long id) {
    return administratorRepository.existiertMitId(id);
  }

  @Transactional(readOnly = true)
  public int anzahl() {
    return administratorRepository.anzahl();
  }

  @Transactional(readOnly = true)
  public boolean isEmpty() {
    return administratorRepository.isEmpty();
  }
}
