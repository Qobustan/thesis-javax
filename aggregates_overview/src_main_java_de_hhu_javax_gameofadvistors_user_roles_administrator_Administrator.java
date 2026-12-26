package de.hhu.javax.gameofadvistors.user_roles.administrator;

/**
 * Domain model for Administrator.
 *
 * <p>NOTE: This class represents GitHub user data loaded from configuration properties.
 * It uses mutable setters to support Spring's @ConfigurationProperties binding.
 * The aggregate boundary is properly managed by AlleAdministratoren, which returns
 * unmodifiable views and prevents direct access to internal state.
 *
 * <p>This is a special case where configuration binding requirements take precedence
 * over typical DDD immutability patterns. The aggregate root (AlleAdministratoren)
 * ensures consistency is not compromised.
 */
public class Administrator implements AdministratorView {
  private String login;
  private long id;
  private String nodeId; // node-getId in properties
  private String avatarUrl; // avatar-url in properties
  private String gravatarId; // gravatar-getId in properties
  private String url;
  private String htmlUrl; // html-url in properties
  private String followersUrl; // followers-url in properties
  private String followingUrl; // following-url in properties
  private String gistsUrl; // gists-url in properties
  private String starredUrl; // starred-url in properties
  private String subscriptionsUrl; // subscriptions-url in properties
  private String organizationsUrl; // organizations-url in properties
  private String reposUrl; // repos-url in properties
  private String eventsUrl; // events-url in properties
  private String receivedEventsUrl; // received-events-url in properties
  private String type;
  private String userViewType; // user-view-type in properties
  private boolean siteAdmin; // site-admin in properties
  private String name;
  private String company;
  private String blog;
  private String location;
  private String email;
  private String hireable;
  private String bio;
  private String twitterUsername; // twitter-username in properties
  private String notificationEmail; // notification-email in properties
  private int publicRepos; // public-repos in properties
  private int publicGists; // public-gists in properties
  private int followers;
  private int following;
  private String createdAt; // created-at in properties
  private String updatedAt; // updated-at in properties

  // === Getter (Interface-Methoden) ===
  @Override
  public String getLogin() {
    return login;
  }

  @Override
  public long getId() {
    return id;
  }

  @Override
  public String getNodeId() {
    return nodeId;
  }

  @Override
  public String getAvatarUrl() {
    return avatarUrl;
  }

  @Override
  public String getGravatarId() {
    return gravatarId;
  }

  @Override
  public String getUrl() {
    return url;
  }

  @Override
  public String getHtmlUrl() {
    return htmlUrl;
  }

  @Override
  public String getFollowersUrl() {
    return followersUrl;
  }

  @Override
  public String getFollowingUrl() {
    return followingUrl;
  }

  @Override
  public String getGistsUrl() {
    return gistsUrl;
  }

  @Override
  public String getStarredUrl() {
    return starredUrl;
  }

  @Override
  public String getSubscriptionsUrl() {
    return subscriptionsUrl;
  }

  @Override
  public String getOrganizationsUrl() {
    return organizationsUrl;
  }

  @Override
  public String getReposUrl() {
    return reposUrl;
  }

  @Override
  public String getEventsUrl() {
