package com.arun.xml_converter;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.controller.MainControllerImpl;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * JavaFX Application class that integrates with Spring Boot
 * Manages the JavaFX lifecycle and Spring context integration
 */
public class JavaFxApplication extends Application {

    private static final Logger logger = LoggingConfig.getLogger(JavaFxApplication.class);
    
    private ConfigurableApplicationContext applicationContext;

    @Override
    public void init() throws Exception {
        logger.info("Initializing JavaFX Application");
        
        try {
            // Initialize Spring Boot context with JavaFX-friendly settings
            applicationContext = new SpringApplicationBuilder(XmlConverterApplication.class)
                    .headless(false) // Important for JavaFX
                    .web(org.springframework.boot.WebApplicationType.NONE) // No web server
                    .run();
            
            logger.info("Spring Boot context initialized successfully");
            
        } catch (Exception e) {
            logger.error("Failed to initialize Spring Boot context", e);
            throw e;
        }
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        logger.info("Starting JavaFX primary stage");
        
        try {
            // Set up the primary stage
            primaryStage.setTitle("XML Converter - Loading...");
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(700);
            
            // Load FXML with Spring-managed controller
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            
            // Get the controller from Spring context
            MainControllerImpl controller = applicationContext.getBean(MainControllerImpl.class);
            loader.setController(controller);
            
            // Set up controller factory to use Spring context
            loader.setControllerFactory(applicationContext::getBean);
            
            Parent root = loader.load();
            
            // Create scene with CSS styling
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
            scene.getStylesheets().add(getClass().getResource("/css/xml-editor.css").toExternalForm());
            
            primaryStage.setScene(scene);
            
            // Publish stage ready event for the controller
            applicationContext.publishEvent(new StageReadyEvent(primaryStage));
            
            // Show the stage
            primaryStage.show();
            
            logger.info("JavaFX primary stage started successfully");
            
            // Handle window close event
            primaryStage.setOnCloseRequest(event -> {
                logger.info("Application close requested");
                
                // Cleanup controller resources
                if (controller != null) {
                    try {
                        controller.cleanup();
                    } catch (Exception e) {
                        logger.warn("Error during controller cleanup", e);
                    }
                }
                
                // Close Spring context
                if (applicationContext != null) {
                    applicationContext.close();
                }
                
                // Exit JavaFX
                Platform.exit();
                
                // Ensure JVM exits
                System.exit(0);
            });
            
        } catch (Exception e) {
            logger.error("Failed to start JavaFX application", e);
            
            // Show error dialog to user
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Application Error");
            alert.setHeaderText("Failed to start XML Converter");
            alert.setContentText("Error: " + e.getMessage());
            alert.showAndWait();
            
            // Cleanup and exit
            if (applicationContext != null) {
                applicationContext.close();
            }
            Platform.exit();
            System.exit(1);
        }
    }

    @Override
    public void stop() throws Exception {
        logger.info("Stopping JavaFX Application");
        
        try {
            // Close Spring Boot context
            if (applicationContext != null) {
                applicationContext.close();
                logger.info("Spring Boot context closed successfully");
            }
            
            // Exit JavaFX platform
            Platform.exit();
            
        } catch (Exception e) {
            logger.error("Error during JavaFX application shutdown", e);
        } finally {
            logger.info("JavaFX Application stopped");
        }
    }

    /**
     * Custom event to signal that JavaFX stage is ready
     */
    public static class StageReadyEvent extends ApplicationEvent {
        
        public StageReadyEvent(Stage stage) {
            super(stage);
        }

        public Stage getStage() {
            return (Stage) getSource();
        }
    }
    
    /**
     * Get the Spring application context
     * @return ConfigurableApplicationContext
     */
    public ConfigurableApplicationContext getApplicationContext() {
        return applicationContext;
    }
}
