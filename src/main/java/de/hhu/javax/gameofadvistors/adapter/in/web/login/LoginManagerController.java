package de.hhu.javax.gameofadvistors.adapter.in.web.login;

import de.hhu.javax.gameofadvistors.general_annotations_production.InactiveBean;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.Legacy;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** Web adapter for login management pages. Part of the Onion Architecture's adapter layer. */
@Legacy(forRemoval = false)
@Controller
@Configuration
public class LoginManagerController {

  @LazyResource
  @GetMapping("/login_failed")
  public @ResponseBody String login_failed() {
    return "login_failed";
  }

  @LazyResource
  @GetMapping("/login_successed")
  public @ResponseBody String login_succeeded() {
    return "login_successed!";
  }

  @InactiveBean(isUsable = true)
  @LazyResource
  public UserDetailsService userDetailsService_unsafe() {
    InMemoryUserDetailsManager user_manager = new InMemoryUserDetailsManager();
    user_manager.createUser(new User("a", "{noop}b", List.of()));
    return user_manager;
  }

  @InactiveBean(isUsable = true)
  @LazyResource
  public UserDetailsService userDetailsService() {
    InMemoryUserDetailsManager user_manager = new InMemoryUserDetailsManager();
    user_manager.createUser(new User("a", "{bcrypt}b", List.of()));
    return user_manager;
  }
}
