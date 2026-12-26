package de.hhu.javax.gameofadvistors.adapter.out.persistence.administrator;

import de.hhu.javax.gameofadvistors.application.ports.out.AdministratorRepository;
import de.hhu.javax.gameofadvistors.domain.model.administrator.Administrator;
import de.hhu.javax.gameofadvistors.domain.model.administrator.AdministratorView;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Repository;

/**
 * Persistence adapter implementing the AdministratorRepository port. This adapter loads
 * administrators from configuration properties (not from a database).
 */
@Repository
@ConfigurationProperties(prefix = "administrator")
public class AdministratorRepositoryAdapter implements AdministratorRepository {

  private Map<String, Administrator> administratoren = new HashMap<>();

  public void setAdministratoren(Map<String, Administrator> administratoren) {
    this.administratoren = administratoren;
  }

  @Override
  public Map<String, AdministratorView> getAdministratoren() {
    return administratoren.entrySet().stream()
        .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
  }

  @Override
  public Optional<AdministratorView> findByKey(String key) {
    return Optional.ofNullable(administratoren.get(key));
  }

  @Override
  public Optional<AdministratorView> findByLogin(String login) {
    if (login == null) {
      return Optional.empty();
    }
    return administratoren.values().stream()
        .filter(admin -> login.equals(admin.getLogin()))
        .map(admin -> (AdministratorView) admin)
        .findFirst();
  }

  @Override
  public Optional<AdministratorView> findById(long id) {
    return administratoren.values().stream()
        .filter(admin -> admin.getId() == id)
        .map(admin -> (AdministratorView) admin)
        .findFirst();
  }

  @Override
  public boolean existiertMitLogin(String login) {
    return findByLogin(login).isPresent();
  }

  @Override
  public boolean existiertMitId(long id) {
    return findById(id).isPresent();
  }

  @Override
  public int anzahl() {
    return administratoren.size();
  }

  @Override
  public boolean isEmpty() {
    return administratoren.isEmpty();
  }
}
