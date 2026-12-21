package com.goalfirst.engine.common.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Goal-First Allocation Engine API",
                version = "3.0",
                description = "Goal and financial profile intake APIs"))
public class OpenApiConfig {
}
