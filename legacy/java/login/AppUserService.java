package de.hhu.javax.gameofadvistors.authentification.security;

import de.hhu.javax.gameofadvistors.general_annotations_production.ProductiveExample;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import java.util.HashSet;
import java.util.Set;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

/*
 * This class enables using our project without having access to the database.
 */

@Component
@Scope("prototype")
public class AppUserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

  private final DefaultOAuth2UserService defaultService = new DefaultOAuth2UserService();

  private ManagedAuthorities roleOfUser;

  @LazyResource
  public ManagedAuthorities getRoleOfUser() {
    return roleOfUser;
  }

  private void setRoleOfUser(ManagedAuthorities roleOfUser) {
    this.roleOfUser = roleOfUser;
  }

  @Override
  public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
    OAuth2User originalUser = defaultService.loadUser(userRequest);
    System.out.println("originalUser = " + originalUser);
    Set<GrantedAuthority> authorities = new HashSet<>(originalUser.getAuthorities());
    switch (getRole(originalUser)) {
      case ROLE_STUDENT:
        {
          authorities.add(new SimpleGrantedAuthority("ROLE_STUDENT"));
          setRoleOfUser(ManagedAuthorities.ROLE_STUDENT);
          break;
        }
      case ROLE_PROFESSOR:
        {
          authorities.add(new SimpleGrantedAuthority("ROLE_PROFESSOR"));
          setRoleOfUser(ManagedAuthorities.ROLE_PROFESSOR);
          break;
        }
      case ROLE_ADMIN:
        {
          authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
          setRoleOfUser(ManagedAuthorities.ROLE_ADMIN);
          break;
        }
      default:
        {
          authorities.add(new SimpleGrantedAuthority("ROLE_UNKNOWN"));
          setRoleOfUser(ManagedAuthorities.ROLE_UNKNOWN);
          break;
        }
    }
    return new DefaultOAuth2User(authorities, originalUser.getAttributes(), "id");
  }

  @ProductiveExample
  private ManagedAuthorities getRole(OAuth2User originalUser) {
    if ("115397165".equals("" + originalUser.getAttribute("id"))) {
      return ManagedAuthorities.ROLE_ADMIN;
    }
    if ("-1".equals("" + originalUser.getAttribute("id"))) {
      return ManagedAuthorities.ROLE_PROFESSOR;
    }
    if ("-2".equals("" + originalUser.getAttribute("id"))) {
      return ManagedAuthorities.ROLE_STUDENT;
    } else {
      return ManagedAuthorities.ROLE_UNKNOWN;
    }
  }
}
