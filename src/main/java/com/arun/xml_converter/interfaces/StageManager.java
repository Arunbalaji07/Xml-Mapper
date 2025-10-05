package com.arun.xml_converter.interfaces;

import javafx.stage.Stage;

/**
 * Interface for managing JavaFX stage setup and lifecycle
 * Follows Single Responsibility Principle - handles only stage-related operations
 */
public interface StageManager {

    /**
     * Setup the primary stage with scene, stylesheets, and properties
     *
     * @param stage      The primary stage to setup
     * @param controller The main controller instance for FXML loading
     */
    void setupPrimaryStage(Stage stage, Object controller);

    /**
     * Get the primary stage
     *
     * @return The primary stage instance
     */
    Stage getPrimaryStage();

    /**
     * Cleanup stage resources
     */
    void cleanup();
}
