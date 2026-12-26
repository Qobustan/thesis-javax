package de.hhu.javax.gameofadvistors.config;

import de.hhu.javax.gameofadvistors.general_annotations_production.ForIDE;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyBean;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;

import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.io.Serial;
import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Security configuration for the application.
 * Part of the Onion Architecture's configuration layer.
 */
@Configuration
@EnableWebSecurity
public non-sealed class SecurityConfig extends SecurityConfigManager implements Serializable {

    @Serial
    private static final long serialVersionUID;

    static {
        serialVersionUID = 3_484_350_494_162_704_965L;
    }

    private static final Logger LOGGER = Logger.getLogger(SecurityConfig.class.getName());

    @Bean
    @NotNull
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/index",
                                "/login",
                                "/register",
                                "/register_forward",
                                "/registrierung/**",
                                "/professoren",
                                "/professoren/**",
                                "/bootstrap/**",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/webjars/**",
                                "/dokumentation/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2Login(httpSecurityOAuth2LoginConfigurer ->
                    httpSecurityOAuth2LoginConfigurer.defaultSuccessUrl("/post_login",true))
                .logout(l -> l.logoutSuccessUrl("/").permitAll());
        return http.build();
    }

    @LazyBean
    @SemiDocumented
    @NotNull
    public CommandLineRunner logEndpoints(@ForIDE(permanent = true) @Autowired(required = false) RequestMappingHandlerMapping handlerMapping) {
        return _ -> {
            if (isOutputOfRegisteredEndpointsIsWanted()) {
                LOGGER.log(Level.FINEST, "Logging endpoints for {0}", handlerMapping.getClass().getName());
            }

            else if (isOutputOfRegisteredEndpointsIsWantedAsLogger()) {
                LOGGER.log(Level.INFO, "=== Registrierte Endpoints ===");
                handlerMapping.getHandlerMethods().forEach((mapping, method) -> LOGGER.log(Level.INFO,mapping + " -> " + method));
                LOGGER.log(Level.INFO, "=============================");
            }
            else if (isOutputOfRegisteredEndpointsIsWantedAsStandardOutput()) {
                System.out.println("=== Registrierte Endpoints ===");
                handlerMapping.getHandlerMethods().forEach((mapping, method) -> System.out.println(mapping + " -> " + method));
                System.out.println("==============================");
            }
        };
    }

}
