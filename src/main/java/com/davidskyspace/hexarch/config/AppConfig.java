package com.davidskyspace.hexarch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * App-level settings, equivalent to the NestJS template's {@code config/app.config.ts}
 * (loaded there via {@code ConfigModule.forRoot({ load: [appConfig] })}). Spring Boot's
 * {@code @ConfigurationProperties} binding is the idiomatic replacement for a hand-rolled
 * config factory: values come from {@code application.yml} / environment variables with
 * the {@code app.*} prefix.
 */
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppConfig {

    /**
     * Mirrors the NestJS template's {@code DEFAULT_CATEGORY} env var, exposed here as a
     * worked example of an app-wide setting that isn't a database credential.
     */
    private String defaultCategory = "default";

    public String getDefaultCategory() {
        return defaultCategory;
    }

    public void setDefaultCategory(String defaultCategory) {
        this.defaultCategory = defaultCategory;
    }
}
