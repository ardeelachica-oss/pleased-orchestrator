package com.pleased.orchestrator.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI orchestratorOpenApi() {
        return new OpenAPI().info(new Info()
                .title("pleased-orchestrator (PoC)")
                .version("0.1.0-poc")
                .description("Internal view of the Orchestrator, behind the API Gateway. Calling it directly, set "
                        + "X-Workspace-Id, X-Client-Application-Id and X-Scopes yourself, as the gateway would. "
                        + "The public contract is integration-gateway-api/docs/openapi-public.yaml."));
    }
}
