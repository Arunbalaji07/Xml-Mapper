package com.arun.xml_converter.interfaces;

import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 * Interface for managing FXML event handlers
 * Follows Single Responsibility Principle - handles only event-related operations
 */
public interface EventHandlerManager {

    /**
     * Handle loading raw XML from file
     *
     * @param primaryStage The primary stage for file chooser
     */
    void handleLoadRawXml(Stage primaryStage);

    /**
     * Handle navigation to SOAP XML tab
     *
     * @param mainTabPane The main tab pane
     * @param soapXmlTab  The SOAP XML tab
     */
    void handleNextToSoap(TabPane mainTabPane, Tab soapXmlTab);

    /**
     * Handle loading SOAP XML from file
     *
     * @param primaryStage The primary stage for file chooser
     */
    void handleLoadSoapXml(Stage primaryStage);

    /**
     * Handle XML processing
     *
     * @param mainTabPane The main tab pane
     * @param resultsTab  The results tab
     */
    void handleProcessXml(TabPane mainTabPane, Tab resultsTab);

    /**
     * Handle navigation back to raw XML tab
     *
     * @param mainTabPane The main tab pane
     * @param rawXmlTab   The raw XML tab
     */
    void handleBackToRaw(TabPane mainTabPane, Tab rawXmlTab);

    /**
     * Handle formatting XML in specified editor
     *
     * @param editorType The type of editor to format
     */
    void handleFormatXml(EditorManager.EditorType editorType);

    /**
     * Handle copying result XML to clipboard
     *
     * @param copyResultXmlButton The copy button for visual feedback
     */
    void handleCopyResultXml(Button copyResultXmlButton);

    /**
     * Handle toggling result XML edit mode
     *
     * @param editResultXmlButton The edit button to update
     */
    void handleEditResultXml(Button editResultXmlButton);

    /**
     * Set the processing state for UI updates
     *
     * @param processing Whether processing is active
     */
    void setProcessingState(boolean processing);

    /**
     * Update the status message
     *
     * @param message The status message to display
     */
    void updateStatus(String message);

    /**
     * Handle saving result XML to file
     *
     * @param primaryStage The primary stage for file chooser
     */
    void handleSaveResultXml(Stage primaryStage);
    
    /**
     * Handle showing find dialog
     *
     * @param primaryStage The primary stage for dialog positioning
     */
    void handleShowFindDialog(Stage primaryStage);
    
    /**
     * Handle showing diff comparison between SOAP XML and result XML
     *
     * @param primaryStage The primary stage for dialog positioning
     */
    void handleShowDiffComparison(Stage primaryStage);
}
