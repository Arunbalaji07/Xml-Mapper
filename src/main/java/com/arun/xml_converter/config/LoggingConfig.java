package com.arun.xml_converter.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for logging setup
 */
@Configuration
public class LoggingConfig {

    /**
     * Create a logger factory bean for dependency injection
     *
     * @return Logger factory
     */
    @Bean
    public org.slf4j.ILoggerFactory loggerFactory() {
        return LoggerFactory.getILoggerFactory();
    }

    /**
     * Utility method to create logger for a class
     *
     * @param clazz The class to create logger for
     * @return Logger instance
     */
    public static Logger getLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }
}
