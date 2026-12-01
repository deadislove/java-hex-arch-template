package com.davidskyspace.hexarch.shared.logger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Thin wrapper around SLF4J so every call site shares a uniform log format, equivalent
 * to the NestJS template's {@code shared/logger/logger.service.ts} (there backed by
 * {@code winston} + {@code winston-daily-rotate-file}; here backed by Logback's
 * {@code RollingFileAppender}, configured in {@code logback-spring.xml} to rotate daily
 * into {@code logs/application-YYYY-MM-DD.log}, spec section 4).
 */
@Component
public class LoggerService {

    private static final Logger LOG = LoggerFactory.getLogger(LoggerService.class);

    public void log(String message) {
        LOG.info(message);
    }

    public void warn(String message) {
        LOG.warn(message);
    }

    public void debug(String message) {
        LOG.debug(message);
    }

    public void error(String message, Throwable throwable) {
        LOG.error(message, throwable);
    }
}
