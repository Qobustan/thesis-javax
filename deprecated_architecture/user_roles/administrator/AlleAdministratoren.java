package de.hhu.javax.gameofadvistors.user_roles.administrator;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.Legacy;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Aggregat-Root: Verwaltet alle Administratoren. Einziger Zugangspunkt zum Administrator-Aggregat
 * von außen.
 *
 * @deprecated This class is part of the old architecture. For new code, use: - Repository port:
 *     de.hhu.javax.gameofadvistors.application.ports.out.AdministratorRepository (future) -
 *     Repository impl:
 *     de.hhu.javax.gameofadvistors.adapter.out.persistence.AdministratorRepositoryImpl (future)
 */
@Deprecated
@Component
@ConfigurationProperties(prefix = "administrator")
public class AlleAdministratoren {

  private Map<String, Administrator> administratoren = new HashMap<>();

  public void setAdministratoren(Map<String, Administrator> administratoren) {
    this.administratoren = administratoren;
  }

  @Legacy
  public void setAdministratorenCleanup(Map<String, Administrator> administratoren) {
    this.administratoren.clear();
    if (administratoren != null) {
      this.administratoren.putAll(administratoren);
    }
  }

  public Map<String, AdministratorView> getAdministratoren() {
    return administratoren.entrySet().stream()
        .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
  }

  public Optional<AdministratorView> findByKey(String key) {
    return Optional.ofNullable(administratoren.get(key));
  }

  public Optional<AdministratorView> findByLogin(String login) {
    if (login == null) {
      return Optional.empty();
    }
    return administratoren.values().stream()
        .filter(admin -> login.equals(admin.getLogin()))
        .map(admin -> (AdministratorView) admin)
        .findFirst();
  }

  public Optional<AdministratorView> findById(long id) {
    return administratoren.values().stream()
        .filter(admin -> admin.getId() == id)
        .map(admin -> (AdministratorView) admin)
        .findFirst();
  }

  public boolean existiertMitLogin(String login) {
    return findByLogin(login).isPresent();
  }

  public boolean existiertMitId(long id) {
    return findById(id).isPresent();
  }

  public int anzahl() {
    return administratoren.size();
  }

  public boolean isEmpty() {
    return administratoren.isEmpty();
  }

  public AdministratorView createAndAdd(
      String key, String login, long id, String name, boolean siteAdmin) {
    Administrator admin = new Administrator();
    admin.setLogin(login);
    admin.setId(id);
    admin.setName(name);
    admin.setSiteAdmin(siteAdmin);
    administratoren.put(key, admin);
    return admin;
  }

  public AdministratorView createAndAddFull(
      String key,
      String login,
      long id,
      String nodeId,
      String avatarUrl,
      String gravatarId,
      String url,
      String htmlUrl,
      String followersUrl,
      String followingUrl,
      String gistsUrl,
      String starredUrl,
      String subscriptionsUrl,
      String organizationsUrl,
      String reposUrl,
      String eventsUrl,
      String receivedEventsUrl,
      String type,
      String userViewType,
      boolean siteAdmin,
      String name,
      String company,
      String blog,
      String location,
      String email,
      String hireable,
      String bio,
      String twitterUsername,
      String notificationEmail,
      int publicRepos,
      int publicGists,
      int followers,
      int following,
      String createdAt,
      String updatedAt) {
    Administrator admin = new Administrator();
    admin.setLogin(login);
    admin.setId(id);
    admin.setNodeId(nodeId);
    admin.setAvatarUrl(avatarUrl);
    admin.setGravatarId(gravatarId);
    admin.setUrl(url);
    admin.setHtmlUrl(htmlUrl);
    admin.setFollowersUrl(followersUrl);
    admin.setFollowingUrl(followingUrl);
    admin.setGistsUrl(gistsUrl);
    admin.setStarredUrl(starredUrl);
    admin.setSubscriptionsUrl(subscriptionsUrl);
    admin.setOrganizationsUrl(organizationsUrl);
    admin.setReposUrl(reposUrl);
    admin.setEventsUrl(eventsUrl);
    admin.setReceivedEventsUrl(receivedEventsUrl);
    admin.setType(type);
    admin.setUserViewType(userViewType);
    admin.setSiteAdmin(siteAdmin);
    admin.setName(name);
    admin.setCompany(company);
    admin.setBlog(blog);
    admin.setLocation(location);
    admin.setEmail(email);
    admin.setHireable(hireable);
    admin.setBio(bio);
    admin.setTwitterUsername(twitterUsername);
    admin.setNotificationEmail(notificationEmail);
    admin.setPublicRepos(publicRepos);
    admin.setPublicGists(publicGists);
    admin.setFollowers(followers);
    admin.setFollowing(following);
    admin.setCreatedAt(createdAt);
    admin.setUpdatedAt(updatedAt);

    administratoren.put(key, admin);
    return admin;
  }

  public boolean remove(String key) {
    return administratoren.remove(key) != null;
  }

  public void clear() {
    administratoren.clear();
  }

  public boolean updateSiteAdmin(String login, boolean siteAdmin) {
    return findAdminByLogin(login)
        .map(
            admin -> {
              admin.setSiteAdmin(siteAdmin);
              return true;
            })
        .orElse(false);
  }

  public boolean updateName(String login, String name) {
    return findAdminByLogin(login)
        .map(
            admin -> {
              admin.setName(name);
              return true;
            })
        .orElse(false);
  }

  public boolean updateFollowers(String login, int followers) {
    return findAdminByLogin(login)
        .map(
            admin -> {
              admin.setFollowers(followers);
              return true;
            })
        .orElse(false);
  }

  public boolean updateFollowing(String login, int following) {
    return findAdminByLogin(login)
        .map(
            admin -> {
              admin.setFollowing(following);
              return true;
            })
        .orElse(false);
  }

  public boolean updatePublicRepos(String login, int publicRepos) {
    return findAdminByLogin(login)
        .map(
            admin -> {
              admin.setPublicRepos(publicRepos);
              return true;
            })
        .orElse(false);
  }

  public boolean updatePublicGists(String login, int publicGists) {
    return findAdminByLogin(login)
        .map(
            admin -> {
              admin.setPublicGists(publicGists);
              return true;
            })
        .orElse(false);
  }

  private Optional<Administrator> findAdminByLogin(String login) {
    if (login == null) {
      return Optional.empty();
    }
    return administratoren.values().stream()
        .filter(admin -> login.equals(admin.getLogin()))
        .findFirst();
  }
}
