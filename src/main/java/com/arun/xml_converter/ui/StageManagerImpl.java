package com.arun.xml_converter.ui;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.AlertService;
import com.arun.xml_converter.interfaces.ApplicationService;
import com.arun.xml_converter.interfaces.StageManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Implementation of StageManager for managing JavaFX stage setup and lifecycle
 * Follows Single Responsibility Principle - handles only stage-related operations
 */
@Component
public class StageManagerImpl implements StageManager {
    
    private static final Logger logger = LoggingConfig.getLogger(StageManagerImpl.class);
    
    @Autowired
    private ApplicationService applicationService;
    
    @Autowired
    private AlertService alertService;
    
    private Stage primaryStage;
    
    @Override
    public void setupPrimaryStage(Stage stage, Object controller) {
        try {
            logger.info("Setting up primary stage");
            
            this.primaryStage = stage;
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            loader.setController(controller);
            Parent root = loader.load();
            
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
            scene.getStylesheets().add(getClass().getResource("/css/xml-editor.css").toExternalForm());
            
            primaryStage.setTitle("XML Converter - Advanced XML Mapping Tool");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(700);
            primaryStage.show();
            
            // Initialize application service
            applicationService.initialize();
            
            logger.info("Primary stage setup completed successfully");
            
        } catch (IOException e) {
            logger.error("Failed to load application", e);
            alertService.showErrorAlert("Failed to load application", e.getMessage());
        }
    }
    
    @Override
    public Stage getPrimaryStage() {
        return primaryStage;
    }
    
    @Override
    public void cleanup() {
        logger.info("Cleaning up stage manager resources");
        
        if (primaryStage != null) {
            primaryStage.close();
            primaryStage = null;
        }
        
        logger.info("Stage manager cleanup completed");
    }
}
