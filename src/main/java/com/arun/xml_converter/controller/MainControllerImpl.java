package com.arun.xml_converter.controller;

import com.arun.xml_converter.JavaFxApplication;
import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.*;
import com.arun.xml_converter.model.XmlProcessingResult;
import com.arun.xml_converter.model.XmlTag;
import com.arun.xml_converter.ui.EventHandlerManagerImpl;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Main controller for the XML Converter application
 * Refactored using modular components following SOLID principles
 * <p>
 * This controller acts as a coordinator, delegating responsibilities to:
 * - EditorManager: Manages XML code editors
 * - TableManager: Manages unmapped tags tables
 * - NavigationManager: Handles navigation between tabs and tags
 * - EventHandlerManager: Processes FXML event handlers
 * - StageManager: Manages JavaFX stage lifecycle
 * <p>
 * BENEFITS OF MODULARIZATION:
 * - Single Responsibility: Each manager has one focused responsibility
 * - Open/Closed: Easy to extend without modifying existing code
 * - Liskov Substitution: Managers can be replaced with different implementations
 * - Interface Segregation: Clean, focused interfaces
 * - Dependency Inversion: Depends on abstractions, not concrete classes
 */
@Component
public class MainControllerImpl implements Initializable, UIController {

    private static final Logger logger = LoggingConfig.getLogger(MainControllerImpl.class);

    // Modular Components - Following Dependency Injection Principle
    @Autowired
    private EditorManager editorManager;

    @Autowired
    private TableManager tableManager;

    @Autowired
    private NavigationManager navigationManager;

    @Autowired
    private EventHandlerManager eventHandlerManager;

    @Autowired
    private StageManager stageManager;

    // FXML Components - UI Elements
    @FXML
    private TabPane mainTabPane;
    @FXML
    private Tab rawXmlTab;
    @FXML
    private Tab soapXmlTab;
    @FXML
    private Tab resultsTab;

    @FXML
    private VBox rawXmlContainer;
    @FXML
    private VBox soapXmlContainer;
    @FXML
    private VBox resultsContainer;

    @FXML
    private Button loadRawXmlButton;
    @FXML
    private Button nextToSoapButton;
    @FXML
    private Button loadSoapXmlButton;
    @FXML
    private Button processXmlButton;
    @FXML
    private Button backToRawButton;
    @FXML
    private Button formatRawXmlButton;
    @FXML
    private Button formatSoapXmlButton;
    @FXML
    private Button saveResultXmlButton;
    @FXML
    private Button diffResultXmlButton;
    @FXML
    private Button copyResultXmlButton;
    @FXML
    private Button editResultXmlButton;
    @FXML
    private Button formatResultXmlButton;

    @FXML
    private Label statusLabel;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private Label mappingStatsLabel;

    @FXML
    private TableView<XmlTag> unmappedSoapTagsTable;
    @FXML
    private TableColumn<XmlTag, String> soapTagNameColumn;
    @FXML
    private TableColumn<XmlTag, String> soapTagValueColumn;
    @FXML
    private TableColumn<XmlTag, String> soapParentPathColumn;
    @FXML
    private TableColumn<XmlTag, Integer> soapLineNumberColumn;

    @FXML
    private TableView<XmlTag> unmappedRawTagsTable;
    @FXML
    private TableColumn<XmlTag, String> rawTagNameColumn;
    @FXML
    private TableColumn<XmlTag, String> rawTagValueColumn;
    @FXML
    private TableColumn<XmlTag, String> rawParentPathColumn;
    @FXML
    private TableColumn<XmlTag, Integer> rawLineNumberColumn;

    @FXML
    private Label unmappedSoapStatsLabel;
    @FXML
    private Label unmappedRawStatsLabel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Initializing Modular Main Controller");

        // Initialize modular components
        initializeComponents();

        // Initially disable tabs except the first one
        soapXmlTab.setDisable(true);
        resultsTab.setDisable(true);

        // Setup keyboard shortcuts
        setupKeyboardShortcuts();

        logger.debug("Main Controller initialization completed");
    }

    /**
     * Setup keyboard shortcuts for the application
     */
    private void setupKeyboardShortcuts() {
        logger.debug("Setting up keyboard shortcuts");

        // Create keyboard shortcuts
        KeyCombination ctrlS = new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN);
        KeyCombination ctrlF = new KeyCodeCombination(KeyCode.F, KeyCombination.CONTROL_DOWN);

        // Add key event handler to the main tab pane
        mainTabPane.setOnKeyPressed(event -> {
            if (ctrlS.match(event)) {
                logger.debug("Ctrl+S pressed - triggering save");
                // Only save if we're on the results tab and have content
                if (resultsTab.isSelected() && !resultsTab.isDisabled()) {
                    handleSaveResultXml();
                    event.consume(); // Prevent further processing
                }
            } else if (ctrlF.match(event)) {
                logger.debug("Ctrl+F pressed - triggering find dialog");
                handleShowFindDialog();
                event.consume(); // Prevent further processing
            }
        });

        // Make sure the tab pane can receive focus for key events
        mainTabPane.setFocusTraversable(true);

        logger.debug("Keyboard shortcuts setup completed");
    }

    /**
     * Initialize all modular components
     * This method coordinates the setup of all specialized managers
     */
    private void initializeComponents() {
        logger.debug("Initializing modular components");

        // Initialize editors
        editorManager.initializeEditors();

        // Initialize tables with navigation callback
        tableManager.initializeTables(
                unmappedSoapTagsTable, soapTagNameColumn, soapTagValueColumn,
                soapParentPathColumn, soapLineNumberColumn,
                unmappedRawTagsTable, rawTagNameColumn, rawTagValueColumn,
                rawParentPathColumn, rawLineNumberColumn,
                this::navigateToTag
        );

        // Setup tab navigation
        navigationManager.setupTabNavigation(mainTabPane);

        // Initialize event handler manager with UI components
        if (eventHandlerManager instanceof EventHandlerManagerImpl) {
            ((EventHandlerManagerImpl) eventHandlerManager).initializeUIComponents(
                    progressBar, processXmlButton, statusLabel, mappingStatsLabel,
                    unmappedSoapStatsLabel, unmappedRawStatsLabel
            );
        }

        // Add editors to containers after initialization
        editorManager.addEditorsToContainers(rawXmlContainer, soapXmlContainer, resultsContainer);

        logger.debug("All modular components initialized successfully");
    }

    @EventListener
    public void onStageReady(JavaFxApplication.StageReadyEvent event) {
        logger.info("Setting up primary stage using StageManager");
        stageManager.setupPrimaryStage(event.getStage(), this);
    }

    // FXML Event Handlers - All delegated to EventHandlerManager
    // This demonstrates the Delegation Pattern and Single Responsibility Principle

    @FXML
    private void handleLoadRawXml() {
        logger.debug("Delegating load raw XML to EventHandlerManager");
        eventHandlerManager.handleLoadRawXml(stageManager.getPrimaryStage());
    }

    @FXML
    private void handleNextToSoap() {
        logger.debug("Delegating next to SOAP to EventHandlerManager");
        eventHandlerManager.handleNextToSoap(mainTabPane, soapXmlTab);
    }

    @FXML
    private void handleLoadSoapXml() {
        logger.debug("Delegating load SOAP XML to EventHandlerManager");
        eventHandlerManager.handleLoadSoapXml(stageManager.getPrimaryStage());
    }

    @FXML
    private void handleProcessXml() {
        logger.debug("Delegating process XML to EventHandlerManager");
        eventHandlerManager.handleProcessXml(mainTabPane, resultsTab);
    }

    @FXML
    private void handleBackToRaw() {
        logger.debug("Delegating back to raw to EventHandlerManager");
        eventHandlerManager.handleBackToRaw(mainTabPane, rawXmlTab);
    }

    @FXML
    private void handleFormatRawXml() {
        logger.debug("Delegating format raw XML to EventHandlerManager");
        eventHandlerManager.handleFormatXml(EditorManager.EditorType.RAW_XML);
    }

    @FXML
    private void handleFormatSoapXml() {
        logger.debug("Delegating format SOAP XML to EventHandlerManager");
        eventHandlerManager.handleFormatXml(EditorManager.EditorType.SOAP_XML);
    }

    @FXML
    private void handleCopyResultXml() {
        logger.debug("Delegating copy result XML to EventHandlerManager");
        eventHandlerManager.handleCopyResultXml(copyResultXmlButton);
    }

    @FXML
    private void handleEditResultXml() {
        logger.debug("Delegating edit result XML to EventHandlerManager");
        eventHandlerManager.handleEditResultXml(editResultXmlButton);
    }

    @FXML
    private void handleSaveResultXml() {
        logger.debug("Delegating save result XML to EventHandlerManager");
        eventHandlerManager.handleSaveResultXml(stageManager.getPrimaryStage());
    }

    @FXML
    private void handleDiffResultXml() {
        logger.debug("Delegating diff result XML to EventHandlerManager");
        eventHandlerManager.handleShowDiffComparison(stageManager.getPrimaryStage());
    }

    @FXML
    private void handleFormatResultXml() {
        logger.debug("Delegating format result XML to EventHandlerManager");
        eventHandlerManager.handleFormatXml(EditorManager.EditorType.RESULT_XML);
    }
    
    /**
     * Handle showing find dialog (triggered by Ctrl+F)
     */
    private void handleShowFindDialog() {
        logger.debug("Delegating show find dialog to EventHandlerManager");
        eventHandlerManager.handleShowFindDialog(stageManager.getPrimaryStage());
    }

    // UIController Interface Implementation - Delegated to appropriate managers
    // This shows how the controller acts as a facade, coordinating between managers

    @Override
    public void setProcessingState(boolean processing) {
        logger.debug("Delegating processing state to EventHandlerManager");
        eventHandlerManager.setProcessingState(processing);
    }

    @Override
    public void updateStatus(String message) {
        logger.debug("Delegating status update to EventHandlerManager");
        eventHandlerManager.updateStatus(message);
    }

    @Override
    public void navigateToTag(XmlTag tag, EditorType editorType) {
        logger.debug("Delegating tag navigation to NavigationManager");
        navigationManager.navigateToTag(tag, editorType, mainTabPane, rawXmlTab, soapXmlTab, resultsTab);
    }

    @Override
    public void displayResults(XmlProcessingResult result) {
        logger.debug("Delegating results display to TableManager");
        tableManager.displayResults(result, unmappedSoapStatsLabel, unmappedRawStatsLabel, mappingStatsLabel);
    }

    @Override
    public void showErrorAlert(String title, String message) {
        logger.debug("Error alert: {} - {}", title, message);
        // This could be delegated to AlertService if needed
    }

    @Override
    public void showWarningAlert(String title, String message) {
        logger.debug("Warning alert: {} - {}", title, message);
        // This could be delegated to AlertService if needed
    }

    @Override
    public void showInfoAlert(String title, String message) {
        logger.debug("Info alert: {} - {}", title, message);
        // This could be delegated to AlertService if needed
    }

    /**
     * Cleanup resources when the controller is destroyed
     * Coordinates cleanup across all managers
     */
    public void cleanup() {
        logger.info("Cleaning up Modular Main Controller resources");

        // Cleanup all modular components
        if (editorManager != null) {
            editorManager.cleanup();
        }

        if (stageManager != null) {
            stageManager.cleanup();
        }

        logger.info("Modular Main Controller cleanup completed");
    }
}
