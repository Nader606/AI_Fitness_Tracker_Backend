package com.nader.fit.fitapp.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Fit App Workout API", version = "1.0", description = "Workout tracking, templates, and analytics"),
        tags = {
                @Tag(name = "Workouts"),
                @Tag(name = "Exercises"),
                @Tag(name = "Sets"),
                @Tag(name = "Templates"),
                @Tag(name = "Analytics")
        }
)
public class OpenApiConfig {
}
