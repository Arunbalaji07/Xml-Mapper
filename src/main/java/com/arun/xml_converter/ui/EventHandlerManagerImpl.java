package com.arun.xml_converter.ui;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.*;
import com.arun.xml_converter.model.XmlProcessingResult;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;

/**
 * Implementation of EventHandlerManager for managing FXML event handlers
 * Follows Single Responsibility Principle - handles only event-related operations
 */
@Component
public class EventHandlerManagerImpl implements EventHandlerManager {

    private static final Logger logger = LoggingConfig.getLogger(EventHandlerManagerImpl.class);

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private FileOperations fileOperations;

    @Autowired
    private AlertService alertService;

    @Autowired
    private EditorManager editorManager;

    @Autowired
    private TableManager tableManager;
    
    @Autowired
    private FindService findService;
    
    @Autowired
    private DiffService diffService;

    // UI Components - injected by main controller
    private ProgressBar progressBar;
    private Button processXmlButton;
    private Label statusLabel;
    private Label mappingStatsLabel;
    private Label unmappedSoapStatsLabel;
    private Label unmappedRawStatsLabel;

    /**
     * Initialize UI components references
     */
    public void initializeUIComponents(ProgressBar progressBar, Button processXmlButton,
                                       Label statusLabel, Label mappingStatsLabel,
                                       Label unmappedSoapStatsLabel, Label unmappedRawStatsLabel) {
        this.progressBar = progressBar;
        this.processXmlButton = processXmlButton;
        this.statusLabel = statusLabel;
        this.mappingStatsLabel = mappingStatsLabel;
        this.unmappedSoapStatsLabel = unmappedSoapStatsLabel;
        this.unmappedRawStatsLabel = unmappedRawStatsLabel;
    }

    @Override
    public void handleLoadRawXml(Stage primaryStage) {
        logger.debug("Handling load raw XML request");

        File file = fileOperations.showXmlFileChooser("Select Raw XML File", primaryStage);
        if (file != null) {
            try {
                String content = fileOperations.loadXmlFromFile(file);
                editorManager.getRawXmlEditor().setContent(content);
                updateStatus("Raw XML loaded successfully");
                logger.info("Raw XML loaded from file: {}", file.getAbsolutePath());
            } catch (Exception e) {
                logger.error("Error loading raw XML file", e);
                alertService.showErrorAlert("Error loading file", e.getMessage());
            }
        }
    }

    @Override
    public void handleNextToSoap(TabPane mainTabPane, Tab soapXmlTab) {
        logger.debug("Handling next to SOAP request");

        String xmlContent = editorManager.getRawXmlEditor().getTextContent().trim();

        if (!applicationService.validateXmlForProcessing(xmlContent, "Raw XML")) {
            alertService.showWarningAlert("Raw XML Required", "Please enter or load valid raw XML content first.");
            return;
        }

        soapXmlTab.setDisable(false);
        mainTabPane.getSelectionModel().select(soapXmlTab);
        updateStatus("Ready to enter SOAP XML template");
        logger.info("Navigated to SOAP XML tab");
    }

    @Override
    public void handleLoadSoapXml(Stage primaryStage) {
        logger.debug("Handling load SOAP XML request");

        File file = fileOperations.showXmlFileChooser("Select SOAP XML Template", primaryStage);
        if (file != null) {
            try {
                String content = fileOperations.loadXmlFromFile(file);
                editorManager.getSoapXmlEditor().setContent(content);
                updateStatus("SOAP XML template loaded successfully");
                logger.info("SOAP XML loaded from file: {}", file.getAbsolutePath());
            } catch (Exception e) {
                logger.error("Error loading SOAP XML file", e);
                alertService.showErrorAlert("Error loading file", e.getMessage());
            }
        }
    }

    @Override
    public void handleProcessXml(TabPane mainTabPane, Tab resultsTab) {
        logger.info("Starting XML processing");

        String soapContent = editorManager.getSoapXmlEditor().getTextContent().trim();

        if (!applicationService.validateXmlForProcessing(soapContent, "SOAP XML")) {
            alertService.showWarningAlert("SOAP XML Required", "Please enter or load valid SOAP XML template first.");
            return;
        }

        setProcessingState(true);

        // Process in background thread
        Task<XmlProcessingResult> task = new Task<XmlProcessingResult>() {
            @Override
            protected XmlProcessingResult call() throws Exception {
                return applicationService.processXmlConversion(
                        editorManager.getRawXmlEditor().getTextContent(),
                        editorManager.getSoapXmlEditor().getTextContent()
                );
            }
        };

        task.setOnSucceeded(e -> {
            XmlProcessingResult result = task.getValue();
            editorManager.getResultXmlEditor().setContent(result.getProcessedXml());

            // Display results in tables
            tableManager.displayResults(result, unmappedSoapStatsLabel, unmappedRawStatsLabel, mappingStatsLabel);

            setProcessingState(false);
            resultsTab.setDisable(false);
            mainTabPane.getSelectionModel().select(resultsTab);
            updateStatus("XML processing completed successfully");
            logger.info("XML processing completed successfully");
        });

        task.setOnFailed(e -> {
            setProcessingState(false);
            Throwable exception = task.getException();
            logger.error("XML processing failed", exception);
            alertService.showErrorAlert("Processing Error", exception.getMessage());
            updateStatus("XML processing failed");
        });

        new Thread(task).start();
    }

    @Override
    public void handleBackToRaw(TabPane mainTabPane, Tab rawXmlTab) {
        logger.debug("Navigating back to raw XML tab");
        mainTabPane.getSelectionModel().select(rawXmlTab);
    }

    @Override
    public void handleFormatXml(EditorManager.EditorType editorType) {
        logger.debug("Formatting {} XML", editorType);
        editorManager.formatXmlInEditor(editorType);
        updateStatus(editorType + " XML formatted");
    }

    @Override
    public void handleCopyResultXml(Button copyResultXmlButton) {
        logger.debug("Copying result XML to clipboard");

        try {
            String xmlContent = editorManager.getResultXmlEditor().getTextContent();
            if (xmlContent == null || xmlContent.trim().isEmpty()) {
                alertService.showWarningAlert("Copy Failed", "There is no XML content in the result editor to copy.");
                return;
            }

            // Copy to system clipboard
            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent content = new ClipboardContent();
            content.putString(xmlContent);
            clipboard.setContent(content);

            updateStatus("XML content copied to clipboard");

            // Provide visual feedback
            Platform.runLater(() -> {
                String originalText = copyResultXmlButton.getText();
                copyResultXmlButton.setText("Copied!");
                copyResultXmlButton.setDisable(true);

                Timeline timeline = new Timeline(
                        new javafx.animation.KeyFrame(javafx.util.Duration.seconds(2), e -> {
                            copyResultXmlButton.setText(originalText);
                            copyResultXmlButton.setDisable(false);
                        })
                );
                timeline.play();
            });

            logger.info("XML content copied to clipboard successfully");

        } catch (Exception e) {
            logger.error("Error copying XML content", e);
            alertService.showWarningAlert("Copy Failed", "Failed to copy XML content: " + e.getMessage());
        }
    }

    @Override
    public void handleEditResultXml(Button editResultXmlButton) {
        logger.debug("Toggling result XML edit mode");

        boolean isEditable = editorManager.getResultXmlEditor().isEditable();
        editorManager.setResultEditorEditable(!isEditable);

        if (!isEditable) {
            editResultXmlButton.setText("Lock XML");
            editResultXmlButton.getStyleClass().remove("secondary-button");
            editResultXmlButton.getStyleClass().add("primary-button");
            updateStatus("Result XML is now editable");
        } else {
            editResultXmlButton.setText("Edit XML");
            editResultXmlButton.getStyleClass().remove("primary-button");
            editResultXmlButton.getStyleClass().add("secondary-button");
            updateStatus("Result XML is now read-only");
        }
    }

    @Override
    public void setProcessingState(boolean processing) {
        logger.debug("Setting processing state: {}", processing);

        Platform.runLater(() -> {
            if (progressBar != null) {
                progressBar.setVisible(processing);
            }
            if (processXmlButton != null) {
                processXmlButton.setDisable(processing);
            }

            if (processing) {
                updateStatus("Processing XML mapping...");
            }
        });
    }

    @Override
    public void updateStatus(String message) {
        if (statusLabel != null) {
            Platform.runLater(() -> statusLabel.setText(message));
        }
    }

    @Override
    public void handleSaveResultXml(Stage primaryStage) {
        logger.debug("Handling save result XML");

        if (editorManager == null || editorManager.getResultXmlEditor() == null) {
            alertService.showWarningAlert("No Content", "No processed XML content to save.");
            return;
        }

        String content = editorManager.getResultXmlEditor().getTextContent();
        if (content == null || content.trim().isEmpty()) {
            alertService.showWarningAlert("No Content", "No processed XML content to save.");
            return;
        }

        try {
            // Create file chooser for saving
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Processed XML");
            fileChooser.setInitialFileName("processed_result.xml");

            // Set extension filters
            FileChooser.ExtensionFilter xmlFilter = new FileChooser.ExtensionFilter("XML Files", "*.xml");
            FileChooser.ExtensionFilter allFilter = new FileChooser.ExtensionFilter("All Files", "*.*");
            fileChooser.getExtensionFilters().addAll(xmlFilter, allFilter);
            fileChooser.setSelectedExtensionFilter(xmlFilter);

            // Show save dialog
            File selectedFile = fileChooser.showSaveDialog(primaryStage);

            if (selectedFile != null) {
                // Save the content to file
                try (FileWriter writer = new FileWriter(selectedFile, StandardCharsets.UTF_8)) {
                    writer.write(content);
                    writer.flush();
                }

                alertService.showInfoAlert("Save Successful",
                        "Processed XML saved successfully to:\n" + selectedFile.getAbsolutePath());
                updateStatus("File saved: " + selectedFile.getName());
                logger.info("Processed XML saved to: {}", selectedFile.getAbsolutePath());
            }

        } catch (Exception e) {
            logger.error("Error saving processed XML", e);
            alertService.showErrorAlert("Save Error", "Failed to save file: " + e.getMessage());
            updateStatus("Save failed");
        }
    }
    
    @Override
    public void handleShowFindDialog(Stage primaryStage) {
        logger.debug("Handling show find dialog request");
        
        // Set the active editor based on current context
        // You can enhance this to detect which editor is currently focused
        findService.setActiveEditor(EditorManager.EditorType.RAW_XML);
        
        // Show the find dialog
        findService.showFindDialog(primaryStage);
        
        updateStatus("Find dialog opened");
    }
    
    @Override
    public void handleShowDiffComparison(Stage primaryStage) {
        logger.debug("Handling show diff comparison request");
        
        try {
            // Get SOAP XML and Result XML content
            String soapXmlContent = editorManager.getSoapXmlEditor().getTextContent();
            String resultXmlContent = editorManager.getResultXmlEditor().getTextContent();
            
            // Validate content
            if (soapXmlContent == null || soapXmlContent.trim().isEmpty()) {
                alertService.showWarningAlert("No SOAP XML", "Please load or enter SOAP XML template first.");
                updateStatus("Diff comparison cancelled - no SOAP XML");
                return;
            }
            
            if (resultXmlContent == null || resultXmlContent.trim().isEmpty()) {
                alertService.showWarningAlert("No Result XML", "Please process XML first to generate result XML.");
                updateStatus("Diff comparison cancelled - no result XML");
                return;
            }
            
            // Show diff dialog
            diffService.showDiffDialog(
                primaryStage,
                "Original SOAP XML Template",
                soapXmlContent,
                "Processed Result XML",
                resultXmlContent
            );
            
            updateStatus("Diff comparison opened");
            logger.info("Diff comparison dialog opened successfully");
            
        } catch (Exception e) {
            logger.error("Error opening diff comparison", e);
            alertService.showErrorAlert("Diff Error", "Failed to open diff comparison: " + e.getMessage());
            updateStatus("Diff comparison failed");
        }
    }
}
