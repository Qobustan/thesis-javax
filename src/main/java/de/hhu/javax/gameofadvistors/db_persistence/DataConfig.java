package de.hhu.javax.gameofadvistors.db_persistence;

import de.hhu.javax.gameofadvistors.general_annotations_production.InactiveBean;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.Legacy;
import jakarta.validation.constraints.FutureOrPresent;
import javax.sql.DataSource;
import org.springframework.boot.jdbc.DataSourceBuilder;

@Legacy(forRemoval = false)
@FutureOrPresent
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
