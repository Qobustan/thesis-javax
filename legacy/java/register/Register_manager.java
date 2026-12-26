package de.hhu.javax.gameofadvistors.authentification.register;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.Legacy;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Controller;

@Legacy(forRemoval = false)
@Controller
@Configuration
public class Register_manager {
  private final Register_manager register_manager;

  private Register_manager(Register_manager register_manager) {
    this.register_manager = register_manager;
  }
}
