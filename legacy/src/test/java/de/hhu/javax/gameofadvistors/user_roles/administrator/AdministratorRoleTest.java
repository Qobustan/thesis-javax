package de.hhu.javax.gameofadvistors.user_roles.administrator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Wir unterdrücken hier ausschließlich die isPresent()-Prüfung. Denn bei Exceptions schlagen Tests
 * sowieso fehl...
 */
@SuppressWarnings("all")
public class AdministratorRoleTest {

  private AlleAdministratoren aggregat;
  private AdministratorView admin;

  /**
   * Angelehnt an die bereits bekannte properties-Datei; die Werte hier sind teilweise
   * zufallsgeneriert...
   */
  @BeforeEach
  void setUp() {
    aggregat = new AlleAdministratoren();
    admin =
        aggregat.createAndAddFull(
            "administrator1", // key (wie in properties)
            "login1", // login
            42L, // getId
            "node123", // nodeId
            "avatar-url", // avatarUrl
            "gravatar-getId", // gravatarId
            "url", // url
            "html-url", // htmlUrl
            "followers-url", // followersUrl
            "following-url", // followingUrl
            "gists-url", // gistsUrl
            "starred-url", // starredUrl
            "subs-url", // subscriptionsUrl
            "orgs-url", // organizationsUrl
            "repos-url", // reposUrl
            "events-url", // eventsUrl
            "recv-events-url", // receivedEventsUrl
            "User", // type
            "view-type", // userViewType
            true, // siteAdmin
            "Firstname Lastname", // name
            "Company", // company
            "myblog.tld", // blog
            "HHU City", // location
            "email@example.com", // email
            "hireable-status", // hireable
            "bio text", // bio
            "exampleUser", // twitterUsername
            "notify@email", // notificationEmail
            12, // publicRepos
            34, // publicGists
            56, // followers
            78, // following
            "2025-12-31T23:59:59Z", // createdAt
            "2026-01-01T00:00:00Z" // updatedAt
            );
  }

  @Test
  void testGetAdministratoren() {
    Map<String, AdministratorView> admins = aggregat.getAdministratoren();
    assertNotNull(admins);
    assertEquals(1, admins.size());
    assertNotNull(admins.get("administrator1"));
    assertEquals("login1", admins.get("administrator1").getLogin());
  }

  @Test
  void testFindByKey() {
    Optional<AdministratorView> found = aggregat.findByKey("administrator1");
    assertTrue(found.isPresent());
    assertEquals("login1", found.get().getLogin());

    Optional<AdministratorView> notFound = aggregat.findByKey("unknown");
    assertFalse(notFound.isPresent());
  }

  @Test
  void testFindByLogin() {
    Optional<AdministratorView> found = aggregat.findByLogin("login1");
    assertTrue(found.isPresent());
    assertEquals("login1", found.get().getLogin());
    assertEquals(42L, found.get().getId());

    Optional<AdministratorView> notFound = aggregat.findByLogin("unknown");
    assertFalse(notFound.isPresent());
  }

  @Test
  void testFindById() {
    Optional<AdministratorView> found = aggregat.findById(42L);
    assertTrue(found.isPresent());
    assertEquals("login1", found.get().getLogin());

    Optional<AdministratorView> notFound = aggregat.findById(99999L);
    assertFalse(notFound.isPresent());
  }

  @Test
  void testExistiertMitLogin() {
    assertTrue(aggregat.existiertMitLogin("login1"));
    assertFalse(aggregat.existiertMitLogin("unknown"));
    assertFalse(aggregat.existiertMitLogin(null));
  }

  @Test
  void testExistiertMitId() {
    assertTrue(aggregat.existiertMitId(42L));
    assertFalse(aggregat.existiertMitId(99999L));
  }

  @Test
  void testAnzahlUndIsEmpty() {
    assertEquals(1, aggregat.anzahl());
    assertFalse(aggregat.isEmpty());

    AlleAdministratoren emptyAggregat = new AlleAdministratoren();
    assertEquals(0, emptyAggregat.anzahl());
    assertTrue(emptyAggregat.isEmpty());
  }

  @Test
  void testCreateAndAdd() {
    aggregat.createAndAdd("administrator2", "login2", 99L, "Another Admin", false);
    assertEquals(2, aggregat.anzahl());

    Optional<AdministratorView> newAdmin = aggregat.findByLogin("login2");
    assertTrue(newAdmin.isPresent());
    assertEquals(99L, newAdmin.get().getId());
    assertEquals("Another Admin", newAdmin.get().getName());
    assertFalse(newAdmin.get().isSiteAdmin());

    // Auch via Key auffindbar
    Optional<AdministratorView> byKey = aggregat.findByKey("administrator2");
    assertTrue(byKey.isPresent());
    assertEquals("login2", byKey.get().getLogin());
  }

  @Test
  void testRemove() {
    assertTrue(aggregat.remove("administrator1"));
    assertFalse(aggregat.existiertMitLogin("login1"));
    assertTrue(aggregat.isEmpty());

    assertFalse(aggregat.remove("unknown"));
  }

  @Test
  void testClear() {
    aggregat.createAndAdd("administrator2", "login2", 2L, "Admin 2", false);
    assertEquals(2, aggregat.anzahl());

    aggregat.clear();
    assertTrue(aggregat.isEmpty());
  }

  @Test
  void testGettersOfAdministrator() {
    assertEquals("login1", admin.getLogin());
    assertEquals(42L, admin.getId());
    assertEquals("node123", admin.getNodeId());
    assertEquals("avatar-url", admin.getAvatarUrl());
    assertEquals("gravatar-getId", admin.getGravatarId());
    assertEquals("url", admin.getUrl());
    assertEquals("html-url", admin.getHtmlUrl());
    assertEquals("followers-url", admin.getFollowersUrl());
    assertEquals("following-url", admin.getFollowingUrl());
    assertEquals("gists-url", admin.getGistsUrl());
    assertEquals("starred-url", admin.getStarredUrl());
    assertEquals("subs-url", admin.getSubscriptionsUrl());
    assertEquals("orgs-url", admin.getOrganizationsUrl());
    assertEquals("repos-url", admin.getReposUrl());
    assertEquals("events-url", admin.getEventsUrl());
    assertEquals("recv-events-url", admin.getReceivedEventsUrl());
    assertEquals("User", admin.getType());
    assertEquals("view-type", admin.getUserViewType());
    assertTrue(admin.isSiteAdmin());
    assertEquals("Firstname Lastname", admin.getName());
    assertEquals("Company", admin.getCompany());
    assertEquals("myblog.tld", admin.getBlog());
    assertEquals("HHU City", admin.getLocation());
    assertEquals("email@example.com", admin.getEmail());
    assertEquals("hireable-status", admin.getHireable());
    assertEquals("bio text", admin.getBio());
    assertEquals("exampleUser", admin.getTwitterUsername());
    assertEquals("notify@email", admin.getNotificationEmail());
    assertEquals(12, admin.getPublicRepos());
    assertEquals(34, admin.getPublicGists());
    assertEquals(56, admin.getFollowers());
    assertEquals(78, admin.getFollowing());
    assertEquals("2025-12-31T23:59:59Z", admin.getCreatedAt());
    assertEquals("2026-01-01T00:00:00Z", admin.getUpdatedAt());
  }

  @Test
  void testUpdateSiteAdmin() {
    assertTrue(admin.isSiteAdmin());

    assertTrue(aggregat.updateSiteAdmin("login1", false));
    assertFalse(aggregat.findByLogin("login1").get().isSiteAdmin());

    assertTrue(aggregat.updateSiteAdmin("login1", true));
    assertTrue(aggregat.findByLogin("login1").get().isSiteAdmin());

    assertFalse(aggregat.updateSiteAdmin("unknown", true));
  }

  @Test
  void testUpdateName() {
    assertTrue(aggregat.updateName("login1", "New Name"));
    assertEquals("New Name", aggregat.findByLogin("login1").get().getName());

    assertFalse(aggregat.updateName("unknown", "Name"));
  }

  @Test
  void testUpdateFollowers() {
    assertTrue(aggregat.updateFollowers("login1", 100));
    assertEquals(100, aggregat.findByLogin("login1").get().getFollowers());

    assertFalse(aggregat.updateFollowers("unknown", 100));
  }

  @Test
  void testUpdateFollowing() {
    assertTrue(aggregat.updateFollowing("login1", 200));
    assertEquals(200, aggregat.findByLogin("login1").get().getFollowing());

    assertFalse(aggregat.updateFollowing("unknown", 200));
  }

  @Test
  void testUpdatePublicRepos() {
    assertTrue(aggregat.updatePublicRepos("login1", 50));
    assertEquals(50, aggregat.findByLogin("login1").get().getPublicRepos());

    assertFalse(aggregat.updatePublicRepos("unknown", 50));
  }

  @Test
  void testUpdatePublicGists() {
    assertTrue(aggregat.updatePublicGists("login1", 25));
    assertEquals(25, aggregat.findByLogin("login1").get().getPublicGists());

    assertFalse(aggregat.updatePublicGists("unknown", 25));
  }

  @Test
  void testDefaultValuesViaMinimalCreate() {
    AdministratorView minimal = aggregat.createAndAdd("minimalKey", "minimal", 1L, null, false);

    assertEquals("minimal", minimal.getLogin());
    assertEquals(1L, minimal.getId());
    assertNull(minimal.getName());
    assertFalse(minimal.isSiteAdmin());

    // Alle anderen Felder sollten null/0 sein
    assertNull(minimal.getNodeId());
    assertNull(minimal.getAvatarUrl());
    assertNull(minimal.getGravatarId());
    assertNull(minimal.getUrl());
    assertNull(minimal.getHtmlUrl());
    assertNull(minimal.getFollowersUrl());
    assertNull(minimal.getFollowingUrl());
    assertNull(minimal.getGistsUrl());
    assertNull(minimal.getStarredUrl());
    assertNull(minimal.getSubscriptionsUrl());
    assertNull(minimal.getOrganizationsUrl());
    assertNull(minimal.getReposUrl());
    assertNull(minimal.getEventsUrl());
    assertNull(minimal.getReceivedEventsUrl());
    assertNull(minimal.getType());
    assertNull(minimal.getUserViewType());
    assertNull(minimal.getCompany());
    assertNull(minimal.getBlog());
    assertNull(minimal.getLocation());
    assertNull(minimal.getEmail());
    assertNull(minimal.getHireable());
    assertNull(minimal.getBio());
    assertNull(minimal.getTwitterUsername());
    assertNull(minimal.getNotificationEmail());
    assertEquals(0, minimal.getPublicRepos());
    assertEquals(0, minimal.getPublicGists());
    assertEquals(0, minimal.getFollowers());
    assertEquals(0, minimal.getFollowing());
    assertNull(minimal.getCreatedAt());
    assertNull(minimal.getUpdatedAt());
  }

  @Test
  void testImmutableMapReturned() {
    Map<String, AdministratorView> admins = aggregat.getAdministratoren();
    assertThrows(
        UnsupportedOperationException.class,
        () -> {
          admins.put("hakerski", null);
        });
  }

  @Test
  void testFindByLoginWithNull() {
    Optional<AdministratorView> result = aggregat.findByLogin(null);
    assertFalse(result.isPresent());
  }

  @Test
  void testMultipleAdministratorsSearchById() {
    aggregat.createAndAdd("administrator2", "login2", 100L, "Admin Two", true);
    aggregat.createAndAdd("administrator3", "login3", 200L, "Admin Three", false);

    assertEquals(3, aggregat.anzahl());

    assertTrue(aggregat.existiertMitId(42L));
    assertTrue(aggregat.existiertMitId(100L));
    assertTrue(aggregat.existiertMitId(200L));
    assertFalse(aggregat.existiertMitId(999L));

    Optional<AdministratorView> admin2 = aggregat.findById(100L);
    assertTrue(admin2.isPresent());
    assertEquals("login2", admin2.get().getLogin());
  }
}
