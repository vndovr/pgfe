package eu.ibagroup.radchuk.pgfe.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("public")
                .pathsToMatch("/ping/**")
                .pathsToExclude("/rqueue/**") // Exclude third-party endpoints
                .build();
    }
}
