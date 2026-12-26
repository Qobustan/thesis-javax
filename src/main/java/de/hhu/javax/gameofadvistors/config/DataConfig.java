package de.hhu.javax.gameofadvistors.config;

import de.hhu.javax.gameofadvistors.db_persistence.annotations.DeprecatedConfiguration;
import de.hhu.javax.gameofadvistors.general_annotations_production.InactiveBean;
import javax.sql.DataSource;
import org.springframework.boot.jdbc.DataSourceBuilder;

/** Database configuration (inactive). Part of the Onion Architecture's configuration layer. */
@DeprecatedConfiguration
@SuppressWarnings("all")
public class DataConfig {

  @InactiveBean
  public DataSource configureDB() {
    DataSourceBuilder<?> dsBuilder = DataSourceBuilder.create();
    dsBuilder.url("jdbc:postgresql://localhost:9997/javax_persistence_db");
    dsBuilder.username("maxim");
    dsBuilder.password("maxim");
    return dsBuilder.build();
  }
}
