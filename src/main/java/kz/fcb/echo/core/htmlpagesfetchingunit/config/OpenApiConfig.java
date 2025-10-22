package kz.fcb.echo.core.htmlpagesfetchingunit.config;


import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@OpenAPIDefinition(info = @Info(title = "HTML pages fetch API service", version = "v1"))
@SecurityScheme(type = SecuritySchemeType.DEFAULT)
public class OpenApiConfig {

    @Bean
    @Profile("default")
    public OpenAPI openApiDevLocal() {
        return new OpenAPI().addServersItem(
                new Server().url("http://127.0.0.1:8089").description("HTML pages fetch API service for local development")
        );
    }

    @Bean
    @Profile("dev")
    public OpenAPI openApiDev() {
        return new OpenAPI().addServersItem(
                new Server().url("http://10.30.10.225:8089").description("HTML pages fetch API service for dev")
        );
    }


}
