package ch.admin.bazg.prezius.register.common;

import jakarta.annotation.PostConstruct;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class LegacyOracleDatabaseInitializer {

    private final DataSource legacyOracleDataSource;

    public LegacyOracleDatabaseInitializer(@Qualifier("legacyOracleDataSource") final DataSource legacyOracleDataSource) {
        this.legacyOracleDataSource = legacyOracleDataSource;
    }

    @PostConstruct
    public void initLegacyOracleSchema() {
        Flyway.configure()
                .dataSource(legacyOracleDataSource)
                .locations("classpath:legacyoracle")
                .baselineOnMigrate(true)
                .load()
                .migrate();
    }
}
