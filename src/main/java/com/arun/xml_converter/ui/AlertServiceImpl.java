package com.arun.xml_converter.ui;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.AlertService;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * Service for showing alert dialogs
 * Implements AlertProvider interface following Dependency Inversion Principle
 * Focuses on UI alerts following Single Responsibility Principle
 */
@Service
public class AlertServiceImpl implements AlertService {
    
    private static final Logger logger = LoggingConfig.getLogger(AlertServiceImpl.class);
    
    @Override
    public void showErrorAlert(String title, String message) {
        logger.warn("Showing error alert: {} - {}", title, message);
        
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    @Override
    public void showWarningAlert(String title, String message) {
        logger.info("Showing warning alert: {} - {}", title, message);
        
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    @Override
    public void showInfoAlert(String title, String message) {
        logger.info("Showing info alert: {} - {}", title, message);
        
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    @Override
    public boolean showConfirmationAlert(String title, String message) {
        logger.info("Showing confirmation alert: {} - {}", title, message);
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        return alert.showAndWait()
                .filter(response -> response == javafx.scene.control.ButtonType.OK)
                .isPresent();
    }
}
