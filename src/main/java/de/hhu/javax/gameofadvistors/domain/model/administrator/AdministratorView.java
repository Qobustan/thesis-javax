package de.hhu.javax.gameofadvistors.domain.model.administrator;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.ToBeClarified;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMemberObjectInterface;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;

@AggregateMemberObjectInterface(forArchUnit = true)
@FutureOrPresent
@SemiDocumented
@Future
@ToBeClarified
@SuppressWarnings("unused")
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
