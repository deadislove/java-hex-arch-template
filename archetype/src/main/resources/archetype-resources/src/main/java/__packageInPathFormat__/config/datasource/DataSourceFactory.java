package ${package}.config.datasource;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Explicit Factory Pattern for {@link DataSource} selection, mirroring the NestJS
 * template's {@code DatabaseFactory.createDatabaseConnection(dbType, ...)} (see
 * {@code infra/typeorm/database/database.config.factory.ts}). Spring's idiomatic
 * answer would be to let {@code DataSourceAutoConfiguration} build the bean per
 * profile from {@code spring.datasource.*} alone, but this keeps "swap the DB
 * without touching domain/application code" an explicit, single file you can read
 * (spec section 3.5).
 *
 * <p>Active profile ({@code spring.profiles.active=h2|postgres|mysql}) selects
 * exactly one {@code @Bean} below; defining it ourselves disables Spring Boot's
 * autoconfigured {@link DataSource} for that profile.
 */
@Configuration
public class DataSourceFactory {

    @Bean
    @Profile("h2")
    public DataSource h2DataSource(
            @Value("${symbol_dollar}{spring.datasource.url}") String url,
            @Value("${symbol_dollar}{spring.datasource.username:sa}") String username,
            @Value("${symbol_dollar}{spring.datasource.password:}") String password) {
        return DataSourceBuilder.create()
                .driverClassName("org.h2.Driver")
                .url(url)
                .username(username)
                .password(password)
                .build();
    }

    @Bean
    @Profile("postgres")
    public DataSource postgresDataSource(
            @Value("${symbol_dollar}{spring.datasource.url}") String url,
            @Value("${symbol_dollar}{spring.datasource.username}") String username,
            @Value("${symbol_dollar}{spring.datasource.password}") String password) {
        return DataSourceBuilder.create()
                .driverClassName("org.postgresql.Driver")
                .url(url)
                .username(username)
                .password(password)
                .build();
    }

    @Bean
    @Profile("mysql")
    public DataSource mysqlDataSource(
            @Value("${symbol_dollar}{spring.datasource.url}") String url,
            @Value("${symbol_dollar}{spring.datasource.username}") String username,
            @Value("${symbol_dollar}{spring.datasource.password}") String password) {
        return DataSourceBuilder.create()
                .driverClassName("com.mysql.cj.jdbc.Driver")
                .url(url)
                .username(username)
                .password(password)
                .build();
    }
}
