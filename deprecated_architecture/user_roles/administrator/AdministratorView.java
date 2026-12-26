package de.hhu.javax.gameofadvistors.user_roles.administrator;

/**
 * View interface for Administrator.
 *
 * @deprecated This interface has been moved to
 *     de.hhu.javax.gameofadvistors.domain.model.administrator.AdministratorView as part of the
 *     Onion Architecture refactoring.
 */
@Deprecated
public interface AdministratorView {
  String getLogin();

  long getId();

  String getNodeId();

  String getAvatarUrl();

  String getGravatarId();

  String getUrl();

  String getHtmlUrl();

  String getFollowersUrl();

  String getFollowingUrl();

  String getGistsUrl();

  String getStarredUrl();

  String getSubscriptionsUrl();

  String getOrganizationsUrl();

  String getReposUrl();

  String getEventsUrl();

  String getReceivedEventsUrl();

  String getType();

  String getUserViewType();

  boolean isSiteAdmin();

  String getName();

  String getCompany();

  String getBlog();

  String getLocation();

  String getEmail();

  String getHireable();

  String getBio();

  String getTwitterUsername();

  String getNotificationEmail();

  int getPublicRepos();

  int getPublicGists();

  int getFollowers();

  int getFollowing();

  String getCreatedAt();

  String getUpdatedAt();
}
