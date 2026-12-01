package com.davidskyspace.hexarch.config.datasource;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.davidskyspace.hexarch.user.domain.entity.UserEntity;
import com.davidskyspace.hexarch.user.domain.port.UserRepositoryPort;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies the "mysql" profile's {@code DataSourceFactory} bean actually connects and
 * persists against a real MySQL instance. Requires a local Docker daemon. Tagged
 * {@code integration} and excluded from the default {@code mvn test} run; run
 * explicitly with: {@code mvn test -Dgroups=integration}.
 */
@Tag("integration")
@SpringBootTest
@ActiveProfiles("mysql")
@Testcontainers
class MysqlDataSourceIntegrationTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0");

    @DynamicPropertySource
    static void mysqlProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @Test
    void persistsAndReadsUserFromRealMysql() {
        UserEntity saved = userRepositoryPort.create(new UserEntity(null, "mysql-user", "mysql-user@example.com"))
                .getValue();

        assertThat(userRepositoryPort.findOne(saved.getId()).getValue()).isPresent();
    }
}
