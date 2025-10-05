package com.arun.xml_converter;

import com.arun.xml_converter.config.LoggingConfig;
import javafx.application.Application;
import org.slf4j.Logger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application class for XML Converter
 * Integrates Spring Boot with JavaFX following modern architecture patterns
 */
@SpringBootApplication
public class XmlConverterApplication {

    private static final Logger logger = LoggingConfig.getLogger(XmlConverterApplication.class);

    public static void main(String[] args) {
        logger.info("Starting XML Converter Application v2.0");
        logger.debug("Application arguments: {}", java.util.Arrays.toString(args));
        
        try {
            // Set system properties for JavaFX
            System.setProperty("prism.lcdtext", "false");
            System.setProperty("prism.text", "t2k");
            
            // Disable JavaFX implicit exit to allow Spring to manage lifecycle
            System.setProperty("javafx.application.implicit.exit", "false");
            
            // Launch JavaFX application which will bootstrap Spring
            logger.info("Launching JavaFX application");
            Application.launch(JavaFxApplication.class, args);
            
        } catch (Exception e) {
            logger.error("Failed to start XML Converter Application", e);
            System.exit(1);
        }
    }
}
