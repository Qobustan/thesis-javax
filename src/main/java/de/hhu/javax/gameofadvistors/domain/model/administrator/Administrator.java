package de.hhu.javax.gameofadvistors.domain.model.administrator;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateRoot;

/**
 * Pure domain entity without Spring annotations. Represents an Administrator in the domain model.
 *
 * <p>NOTE: This class represents GitHub user data loaded from configuration properties. It uses
 * mutable setters to support Spring's @ConfigurationProperties binding. The aggregate boundary is
 * properly managed by AlleAdministratoren, which returns unmodifiable views and prevents direct
 * access to internal state.
 *
 * <p>This is a special case where configuration binding requirements take precedence over typical
 * DDD immutability patterns. The aggregate root (AlleAdministratoren) ensures consistency is not
 * compromised.
 */
@AggregateRoot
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
    return eventsUrl;
  }

  @Override
  public String getReceivedEventsUrl() {
    return receivedEventsUrl;
  }

  @Override
  public String getType() {
    return type;
  }

  @Override
  public String getUserViewType() {
    return userViewType;
  }

  @Override
  public boolean isSiteAdmin() {
    return siteAdmin;
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public String getCompany() {
    return company;
  }

  @Override
  public String getBlog() {
    return blog;
  }

  @Override
  public String getLocation() {
    return location;
  }

  @Override
  public String getEmail() {
    return email;
  }

  @Override
  public String getHireable() {
    return hireable;
  }

  @Override
  public String getBio() {
    return bio;
  }

  @Override
  public String getTwitterUsername() {
    return twitterUsername;
  }

  @Override
  public String getNotificationEmail() {
    return notificationEmail;
  }

  @Override
  public int getPublicRepos() {
    return publicRepos;
  }

  @Override
  public int getPublicGists() {
    return publicGists;
  }

  @Override
  public int getFollowers() {
    return followers;
  }

  @Override
  public int getFollowing() {
    return following;
  }

  @Override
  public String getCreatedAt() {
    return createdAt;
  }

  @Override
  public String getUpdatedAt() {
    return updatedAt;
  }

  // === Setter ===
  public void setLogin(String login) {
    this.login = login;
  }

  public void setId(long id) {
    this.id = id;
  }

  public void setNodeId(String nodeId) {
    this.nodeId = nodeId;
  }

  public void setAvatarUrl(String avatarUrl) {
    this.avatarUrl = avatarUrl;
  }

  public void setGravatarId(String gravatarId) {
    this.gravatarId = gravatarId;
  }

  public void setUrl(String url) {
    this.url = url;
  }

  public void setHtmlUrl(String htmlUrl) {
    this.htmlUrl = htmlUrl;
  }

  public void setFollowersUrl(String followersUrl) {
    this.followersUrl = followersUrl;
  }

  public void setFollowingUrl(String followingUrl) {
    this.followingUrl = followingUrl;
  }

  public void setGistsUrl(String gistsUrl) {
    this.gistsUrl = gistsUrl;
  }

  public void setStarredUrl(String starredUrl) {
    this.starredUrl = starredUrl;
  }

  public void setSubscriptionsUrl(String subscriptionsUrl) {
    this.subscriptionsUrl = subscriptionsUrl;
  }

  public void setOrganizationsUrl(String organizationsUrl) {
    this.organizationsUrl = organizationsUrl;
  }

  public void setReposUrl(String reposUrl) {
    this.reposUrl = reposUrl;
  }

  public void setEventsUrl(String eventsUrl) {
    this.eventsUrl = eventsUrl;
  }

  public void setReceivedEventsUrl(String receivedEventsUrl) {
    this.receivedEventsUrl = receivedEventsUrl;
  }

  public void setType(String type) {
    this.type = type;
  }

  public void setUserViewType(String userViewType) {
    this.userViewType = userViewType;
  }

  public void setSiteAdmin(boolean siteAdmin) {
    this.siteAdmin = siteAdmin;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setCompany(String company) {
    this.company = company;
  }

  public void setBlog(String blog) {
    this.blog = blog;
  }

  public void setLocation(String location) {
    this.location = location;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public void setHireable(String hireable) {
    this.hireable = hireable;
  }

  public void setBio(String bio) {
    this.bio = bio;
  }

  public void setTwitterUsername(String twitterUsername) {
    this.twitterUsername = twitterUsername;
  }

  public void setNotificationEmail(String notificationEmail) {
    this.notificationEmail = notificationEmail;
  }

  public void setPublicRepos(int publicRepos) {
    this.publicRepos = publicRepos;
  }

  public void setPublicGists(int publicGists) {
    this.publicGists = publicGists;
  }

  public void setFollowers(int followers) {
    this.followers = followers;
  }

  public void setFollowing(int following) {
    this.following = following;
  }

  public void setCreatedAt(String createdAt) {
    this.createdAt = createdAt;
  }

  public void setUpdatedAt(String updatedAt) {
    this.updatedAt = updatedAt;
  }
}
