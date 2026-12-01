package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@Profile("!dev & !local") // we don't want synchronization on dev, or on local by default
@EnableJpaRepositories(
        basePackages = "ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories",
        entityManagerFactoryRef = "legacyOracleEntityManagerFactory",
        transactionManagerRef = "legacyOracleTransactionManager")
@EnableTransactionManagement
class LegacyOracleDataSourceConfiguration {

    @Value("${spring.legacy-oracle-datasource.hikari.schema}")
    private String schema;

    @Value("${spring.legacy-oracle-datasource.hibernate.ddl-auto}")
    private String ddlAuto;

    @Bean(defaultCandidate = false)
    @ConfigurationProperties(prefix = "spring.legacy-oracle-datasource")
    DataSourceProperties legacyOracleDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(defaultCandidate = false)
    @ConfigurationProperties(prefix = "spring.legacy-oracle-datasource.hikari")
    public DataSource legacyOracleDataSource(@Qualifier("legacyOracleDataSourceProperties") final DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    @Bean(defaultCandidate = false)
    public LocalContainerEntityManagerFactoryBean legacyOracleEntityManagerFactory(
            final EntityManagerFactoryBuilder builder, @Qualifier("legacyOracleDataSource") final DataSource dataSource) {

        final Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.default_schema", schema);
        properties.put("hibernate.hbm2ddl.auto", ddlAuto);

        return builder
                .dataSource(dataSource)
                .packages("ch.admin.bazg.prezius.register.domain.legacy")
                .persistenceUnit("legacyOraclePU")
                .properties(properties)
                .build();
    }

    @Bean(defaultCandidate = false)
    public PlatformTransactionManager legacyOracleTransactionManager(
            @Qualifier("legacyOracleEntityManagerFactory") final EntityManagerFactory entityManagerFactory) {

        return new JpaTransactionManager(entityManagerFactory);
    }

}
