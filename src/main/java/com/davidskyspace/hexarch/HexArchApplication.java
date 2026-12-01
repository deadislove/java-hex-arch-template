package com.davidskyspace.hexarch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot bootstrap, equivalent to the NestJS template's {@code main.ts} +
 * {@code app.module.ts}. There is no explicit module graph to assemble here:
 * component scanning (rooted at this class's package) plus each domain's
 * {@code XxxModuleConfig} is the Spring-idiomatic replacement for NestJS's
 * {@code ModuleLoader.load()}.
 */
@SpringBootApplication
public class HexArchApplication {

    public static void main(String[] args) {
        SpringApplication.run(HexArchApplication.class, args);
    }
}
