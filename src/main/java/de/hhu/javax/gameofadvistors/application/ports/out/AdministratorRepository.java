package de.hhu.javax.gameofadvistors.application.ports.out;

import de.hhu.javax.gameofadvistors.domain.model.administrator.AdministratorView;
import java.util.Map;
import java.util.Optional;

/**
 * Output port for Administrator persistence in Onion Architecture. This port is implemented by the
 * persistence adapter.
 */
public interface AdministratorRepository {

  /**
   * Retrieves all administrators.
   *
   * @return Map of administrators with their keys
   */
  Map<String, AdministratorView> getAdministratoren();

  /**
   * Finds an administrator by their configuration key.
   *
   * @param key The configuration key
   * @return Optional containing the administrator if found
   */
  Optional<AdministratorView> findByKey(String key);

  /**
   * Finds an administrator by login username.
   *
   * @param login The login username
   * @return Optional containing the administrator if found
   */
  Optional<AdministratorView> findByLogin(String login);

  /**
   * Finds an administrator by ID.
   *
   * @param id The administrator ID
   * @return Optional containing the administrator if found
   */
  Optional<AdministratorView> findById(long id);

  /**
   * Checks if an administrator exists with given login.
   *
   * @param login The login username
   * @return true if administrator exists
   */
  boolean existiertMitLogin(String login);

  /**
   * Checks if an administrator exists with given ID.
   *
   * @param id The administrator ID
   * @return true if administrator exists
   */
  boolean existiertMitId(long id);

  /**
   * Returns the number of administrators.
   *
   * @return count of administrators
   */
  int anzahl();

  /**
   * Checks if repository is empty.
   *
   * @return true if no administrators exist
   */
  boolean isEmpty();
}
