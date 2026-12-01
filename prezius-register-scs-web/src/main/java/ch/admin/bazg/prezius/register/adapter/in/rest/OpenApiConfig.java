package ch.admin.bazg.prezius.register.adapter.in.rest;

import ch.admin.bazg.prezius.register.PreziusRegisterApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(
                title = "Register Service API"
        ),
        security = {@SecurityRequirement(name = "OIDC")}
)
@Configuration
class OpenApiConfig {

    @Bean
    GroupedOpenApi testApi() {
        return GroupedOpenApi.builder()
                             .group("Test API")
                             .pathsToMatch("/test-api/**")
                             .packagesToScan(PreziusRegisterApplication.class.getPackageName())
                             .build();
    }

    @Bean
    GroupedOpenApi devOpsApi() {
        return GroupedOpenApi.builder()
                             .group("DevOps API")
                             .pathsToMatch("/devops-api/**")
                             .packagesToScan(this.getClass().getPackageName())
                             .build();
    }

    @Bean
    GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                             .group("Public API")
                             .pathsToMatch("/public-api/**")
                             .packagesToScan(PreziusRegisterApplication.class.getPackageName())
                             .build();
    }

    @Bean
    GroupedOpenApi autorisaziunAPi() {
        return GroupedOpenApi.builder()
                .group("Autorisaziun API")
                .pathsToMatch("/autorisaziun-api/**")
                .packagesToScan(PreziusRegisterApplication.class.getPackageName())
                .build();
    }

    @Bean
    GroupedOpenApi uiApi() {
        return GroupedOpenApi.builder()
                             .group("UI API")
                             .pathsToMatch("/ui-api/**")
                             .packagesToScan(PreziusRegisterApplication.class.getPackageName())
                             .build();
    }

}
