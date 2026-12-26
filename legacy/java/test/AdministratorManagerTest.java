package de.hhu.javax.gameofadvistors.security_tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.hhu.javax.gameofadvistors.user_roles.administrator.AdministratorView;
import de.hhu.javax.gameofadvistors.user_roles.administrator.AlleAdministratoren;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@Deprecated(forRemoval = true)
public class AdministratorManagerTest {

  private AlleAdministratoren manager;
  private AdministratorView admin;

  /**
   * Angelehnt an die bereits bekannte properties-Datei; die Werte hier sind teilweise
   * zufallsgeneriert...
   */
  @BeforeEach
  void setUp() {
    manager = new AlleAdministratoren();
    admin = new AdministratorView();
    admin.setLogin("login1");
    admin.setId(42L);
    admin.setNodeId("node123");
    admin.setAvatarUrl("avatar-url");
    admin.setGravatarId("gravatar-id");
    admin.setUrl("url");
    admin.setHtmlUrl("html-url");
    admin.setFollowersUrl("followers-url");
    admin.setFollowingUrl("following-url");
    admin.setGistsUrl("gists-url");
    admin.setStarredUrl("starred-url");
    admin.setSubscriptionsUrl("subs-url");
    admin.setOrganizationsUrl("orgs-url");
    admin.setReposUrl("repos-url");
    admin.setEventsUrl("events-url");
    admin.setReceivedEventsUrl("recv-events-url");
    admin.setType("User");
    admin.setUserViewType("view-type");
    admin.setSiteAdmin(true);
    admin.setName("Firstname Lastname");
    admin.setCompany("Company");
    admin.setBlog("myblog.tld");
    admin.setLocation("HHU City");
    admin.setEmail("email@example.com");
    admin.setHireable("hireable-status");
    admin.setBio("bio text");
    admin.setTwitterUsername("exampleUser");
    admin.setNotificationEmail("notify@email");
    admin.setPublicRepos(12);
    admin.setPublicGists(34);
    admin.setFollowers(56);
    admin.setFollowing(78);
    admin.setCreatedAt("2025-12-31T23:59:59Z");
    admin.setUpdatedAt("2026-01-01T00:00:00Z");
    Map<String, AdministratorManager.Administrator> admins = new HashMap<>();
    admins.put(admin.getLogin(), admin);
    manager.setAdministratoren(admins);
  }

  @Test
  void testGetAndSetAdministratoren() {
    Map<String, AdministratorManager.Administrator> admins = manager.getAdministratoren();
    assertNotNull(admins);
    assertEquals(1, admins.size());
    assertSame(admin, admins.get("login1"));

    // Test Collections.emptyMap mutation
    AdministratorManager emptyManager = new AdministratorManager();
    assertTrue(emptyManager.getAdministratoren().isEmpty());
  }

  @Test
  void testSetAndGettersOfAdministrator() {
    assertEquals("login1", admin.getLogin());
    assertEquals(42L, admin.getId());
    assertEquals("node123", admin.getNodeId());
    assertEquals("avatar-url", admin.getAvatarUrl());
    assertEquals("gravatar-id", admin.getGravatarId());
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
    admin.setSiteAdmin(false);
    assertFalse(admin.isSiteAdmin());
    admin.setSiteAdmin(true);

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
  void testSettersUpdateValues() {
    AdministratorManager.Administrator a = new AdministratorManager.Administrator();

    a.setLogin("l2");
    assertEquals("l2", a.getLogin());

    a.setId(99L);
    assertEquals(99L, a.getId());

    a.setNodeId("nid");
    assertEquals("nid", a.getNodeId());

    a.setAvatarUrl("aurl");
    assertEquals("aurl", a.getAvatarUrl());

    a.setGravatarId("gid");
    assertEquals("gid", a.getGravatarId());

    a.setUrl("u");
    assertEquals("u", a.getUrl());

    a.setHtmlUrl("hu");
    assertEquals("hu", a.getHtmlUrl());

    a.setFollowersUrl("fur");
    assertEquals("fur", a.getFollowersUrl());

    a.setFollowingUrl("filu");
    assertEquals("filu", a.getFollowingUrl());

    a.setGistsUrl("gu");
    assertEquals("gu", a.getGistsUrl());

    a.setStarredUrl("su");
    assertEquals("su", a.getStarredUrl());

    a.setSubscriptionsUrl("subsu");
    assertEquals("subsu", a.getSubscriptionsUrl());

    a.setOrganizationsUrl("orgs");
    assertEquals("orgs", a.getOrganizationsUrl());

    a.setReposUrl("repu");
    assertEquals("repu", a.getReposUrl());

    a.setEventsUrl("eu");
    assertEquals("eu", a.getEventsUrl());

    a.setReceivedEventsUrl("reu");
    assertEquals("reu", a.getReceivedEventsUrl());

    a.setType("T");
    assertEquals("T", a.getType());

    a.setUserViewType("UVT");
    assertEquals("UVT", a.getUserViewType());

    a.setSiteAdmin(true);
    assertTrue(a.isSiteAdmin());
    a.setSiteAdmin(false);
    assertFalse(a.isSiteAdmin());

    a.setName("n1");
    assertEquals("n1", a.getName());

    a.setCompany("comp");
    assertEquals("comp", a.getCompany());

    a.setBlog("b");
    assertEquals("b", a.getBlog());

    a.setLocation("loc");
    assertEquals("loc", a.getLocation());

    a.setEmail("em@i.l");
    assertEquals("em@i.l", a.getEmail());

    a.setHireable("hbl");
    assertEquals("hbl", a.getHireable());

    a.setBio("bio2");
    assertEquals("bio2", a.getBio());

    a.setTwitterUsername("tw");
    assertEquals("tw", a.getTwitterUsername());

    a.setNotificationEmail("notif@email");
    assertEquals("notif@email", a.getNotificationEmail());

    a.setPublicRepos(101);
    assertEquals(101, a.getPublicRepos());

    a.setPublicGists(202);
    assertEquals(202, a.getPublicGists());

    a.setFollowers(303);
    assertEquals(303, a.getFollowers());

    a.setFollowing(404);
    assertEquals(404, a.getFollowing());

    a.setCreatedAt("2025-12-31");
    assertEquals("2025-12-31", a.getCreatedAt());

    a.setUpdatedAt("2026-01-01");
    assertEquals("2026-01-01", a.getUpdatedAt());
  }

  /** Wir fragen einfach die zufallsgenerierten Werte ab... */
  @Test
  void testAdministratorDefaultValues() {
    AdministratorManager.Administrator a = new AdministratorManager.Administrator();
    assertNull(a.getLogin());
    assertEquals(0, a.getId());
    assertNull(a.getNodeId());
    assertNull(a.getAvatarUrl());
    assertNull(a.getGravatarId());
    assertNull(a.getUrl());
    assertNull(a.getHtmlUrl());
    assertNull(a.getFollowersUrl());
    assertNull(a.getFollowingUrl());
    assertNull(a.getGistsUrl());
    assertNull(a.getStarredUrl());
    assertNull(a.getSubscriptionsUrl());
    assertNull(a.getOrganizationsUrl());
    assertNull(a.getReposUrl());
    assertNull(a.getEventsUrl());
    assertNull(a.getReceivedEventsUrl());
    assertNull(a.getType());
    assertNull(a.getUserViewType());
    assertFalse(a.isSiteAdmin());
    assertNull(a.getName());
    assertNull(a.getCompany());
    assertNull(a.getBlog());
    assertNull(a.getLocation());
    assertNull(a.getEmail());
    assertNull(a.getHireable());
    assertNull(a.getBio());
    assertNull(a.getTwitterUsername());
    assertNull(a.getNotificationEmail());
    assertEquals(0, a.getPublicRepos());
    assertEquals(0, a.getPublicGists());
    assertEquals(0, a.getFollowers());
    assertEquals(0, a.getFollowing());
    assertNull(a.getCreatedAt());
    assertNull(a.getUpdatedAt());
  }
}
