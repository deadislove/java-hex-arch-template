package com.davidskyspace.hexarch;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test: the whole Spring context (all domain packages, DataSourceFactory,
 * DatabaseConfig, shared/*) wires up without errors on the h2 profile.
 */
@SpringBootTest
class HexArchApplicationTests {

    @Test
    void contextLoads() {
    }
}
