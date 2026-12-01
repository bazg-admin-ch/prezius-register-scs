package ch.admin.bazg.prezius.register.config;

import ch.admin.bazg.prezius.register.PreziusRegisterApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationPropertiesScan(basePackageClasses = PreziusRegisterApplication.class)
class PropertiesScanConfig {
}
