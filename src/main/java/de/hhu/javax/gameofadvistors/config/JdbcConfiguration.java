package de.hhu.javax.gameofadvistors.config;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions;
import org.springframework.data.relational.core.mapping.NamingStrategy;
import org.springframework.data.relational.core.mapping.RelationalPersistentProperty;

/**
 * Configuration for Spring Data JDBC to use lowercase snake_case naming for database columns and
 * tables, and to handle custom type conversions.
 */
@Configuration
public class JdbcConfiguration {

  private static final Logger LOG = LoggerFactory.getLogger(JdbcConfiguration.class);

  @Bean
  @Primary
  public NamingStrategy namingStrategy() {
    return new NamingStrategy() {

      @Override
      public String getTableName(Class<?> type) {
        return NamingStrategy.super.getTableName(type).toLowerCase();
      }

      @Override
      public String getColumnName(RelationalPersistentProperty property) {
        String propertyName = property.getName();
        return toSnakeCase(propertyName).toLowerCase();
      }

      private String toSnakeCase(String camelCase) {
        if (camelCase == null) {
          return null;
        }
        return camelCase
            .replaceAll("([a-z])([A-Z])", "$1_$2")
            .replaceAll("([A-Z])([A-Z][a-z])", "$1_$2");
      }
    };
  }

  @Bean
  public JdbcCustomConversions jdbcCustomConversions() {
    return new JdbcCustomConversions(List.of(new PostgresStringToLocalDateTimeConverter()));
  }

  @ReadingConverter
  static class PostgresStringToLocalDateTimeConverter implements Converter<String, LocalDateTime> {

    @Override
    public LocalDateTime convert(String source) {
      if (source == null || source.isBlank()) {
        return null;
      }
      return LocalDateTime.parse(source.replace(' ', 'T'));
    }
  }

  @PostConstruct
  void logRegistration() {
    LOG.info(
        "Custom NamingStrategy bean registered: using snake_case lowercase for tables/columns");
  }
}
