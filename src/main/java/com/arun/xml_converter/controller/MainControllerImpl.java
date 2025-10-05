package com.arun.xml_converter.controller;

import com.arun.xml_converter.JavaFxApplication;
import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.AlertService;
import com.arun.xml_converter.interfaces.ApplicationService;
import com.arun.xml_converter.interfaces.CodeEditor;
import com.arun.xml_converter.interfaces.FileOperations;
import com.arun.xml_converter.interfaces.NavigationService;
import com.arun.xml_converter.interfaces.UIController;
import com.arun.xml_converter.interfaces.XmlFormatter;
import com.arun.xml_converter.interfaces.XmlValidator;
import com.arun.xml_converter.model.XmlProcessingResult;
import com.arun.xml_converter.model.XmlTag;
import com.arun.xml_converter.ui.XmlCodeEditorImpl;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.TableCell;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Main controller for the XML Converter application
 * Refactored to follow SOLID principles with proper separation of concerns
 */
@Component
public class MainControllerImpl implements Initializable, UIController {

    private static final Logger logger = LoggingConfig.getLogger(MainControllerImpl.class);

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private FileOperations fileOperations;

    @Autowired
    private AlertService alertService;

    @Autowired
    private NavigationService navigationService;
    
    @Autowired
    private XmlValidator xmlValidator;
    
    @Autowired
    private XmlFormatter xmlFormatter;

    // FXML Components
    @FXML private TabPane mainTabPane;
    @FXML private Tab rawXmlTab;
    @FXML private Tab soapXmlTab;
    @FXML private Tab resultsTab;
    
    @FXML private VBox rawXmlContainer;
    @FXML private VBox soapXmlContainer;
    @FXML private VBox resultsContainer;
    
    @FXML private Button loadRawXmlButton;
    @FXML private Button nextToSoapButton;
    @FXML private Button loadSoapXmlButton;
    @FXML private Button processXmlButton;
    @FXML private Button backToRawButton;
    @FXML private Button formatRawXmlButton;
    @FXML private Button formatSoapXmlButton;
    @FXML private Button copyResultXmlButton;
    @FXML private Button editResultXmlButton;
    @FXML private Button formatResultXmlButton;
    
    @FXML private Label statusLabel;
    @FXML private ProgressBar progressBar;
    @FXML private Label mappingStatsLabel;
    
    @FXML private TableView<XmlTag> unmappedSoapTagsTable;
    @FXML private TableColumn<XmlTag, String> soapTagNameColumn;
    @FXML private TableColumn<XmlTag, String> soapTagValueColumn;
    @FXML private TableColumn<XmlTag, String> soapParentPathColumn;
    @FXML private TableColumn<XmlTag, Integer> soapLineNumberColumn;
    
    @FXML private TableView<XmlTag> unmappedRawTagsTable;
    @FXML private TableColumn<XmlTag, String> rawTagNameColumn;
    @FXML private TableColumn<XmlTag, String> rawTagValueColumn;
    @FXML private TableColumn<XmlTag, String> rawParentPathColumn;
    @FXML private TableColumn<XmlTag, Integer> rawLineNumberColumn;
    
    @FXML private Label unmappedSoapStatsLabel;
    @FXML private Label unmappedRawStatsLabel;

    // Code Editors
    private CodeEditor rawXmlEditor;
    private CodeEditor soapXmlEditor;
    private CodeEditor resultXmlEditor;

    private Stage primaryStage;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Initializing Main Controller");
        
        setupCodeEditors();
        setupUnmappedTagsTables();
        setupTabNavigation();
        setupEventHandlers();
        
        // Initially disable tabs except the first one
        soapXmlTab.setDisable(true);
        resultsTab.setDisable(true);
        
        logger.debug("Main Controller initialization completed");
    }

    @EventListener
    public void onStageReady(JavaFxApplication.StageReadyEvent event) {
        try {
            logger.info("Setting up primary stage");
            
            this.primaryStage = event.getStage();
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            loader.setController(this);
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

    private void setupCodeEditors() {
        logger.debug("Setting up code editors");
        
        try {
            // Create code editors (not managed by Spring to avoid conflicts)
            rawXmlEditor = createCodeEditor("Raw XML Editor");
            soapXmlEditor = createCodeEditor("SOAP XML Editor");
            resultXmlEditor = createCodeEditor("Result XML Editor");
            
            // Make result editor initially read-only
            resultXmlEditor.setEditable(false);
            
            // Set placeholder text
            rawXmlEditor.setContent("<!-- Enter your raw XML here -->");
            soapXmlEditor.setContent("<!-- Enter your SOAP XML template here -->");
            
            logger.debug("Code editors setup completed successfully");
        } catch (Exception e) {
            logger.error("Failed to setup code editors", e);
            throw new RuntimeException("Failed to initialize code editors", e);
        }
    }
    
    /**
     * Create a new code editor instance with injected dependencies
     */
    private CodeEditor createCodeEditor(String name) {
        logger.debug("Creating code editor: {}", name);
        return new XmlCodeEditorImpl(xmlValidator, xmlFormatter);
    }

    private void setupUnmappedTagsTables() {
        logger.debug("Setting up unmapped tags tables");
        
        // Setup SOAP unmapped tags table
        if (unmappedSoapTagsTable != null) {
            soapTagNameColumn.setCellValueFactory(new PropertyValueFactory<>("tagName"));
            soapTagValueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
            soapParentPathColumn.setCellValueFactory(new PropertyValueFactory<>("parentPath"));
            soapLineNumberColumn.setCellValueFactory(new PropertyValueFactory<>("lineNumber"));
            
            // Custom cell factory for value column to show "null" for empty values
            soapTagValueColumn.setCellFactory(column -> new TableCell<XmlTag, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else if (item.trim().isEmpty()) {
                        setText("null");
                        setStyle("-fx-text-fill: #888888; -fx-font-style: italic;");
                    } else {
                        setText(item);
                        setStyle("");
                    }
                }
            });
            
            // Custom cell factory for line number column to show "-" for unknown lines
            soapLineNumberColumn.setCellFactory(column -> new TableCell<XmlTag, Integer>() {
                @Override
                protected void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setAlignment(javafx.geometry.Pos.CENTER);
                    } else if (item == -1) {
                        setText("-");
                        setStyle("-fx-text-fill: #888888; -fx-font-style: italic; -fx-alignment: center;");
                        setAlignment(javafx.geometry.Pos.CENTER);
                    } else {
                        setText(String.valueOf(item));
                        setStyle("-fx-text-fill: #0066cc; -fx-font-weight: bold; -fx-alignment: center;");
                        setAlignment(javafx.geometry.Pos.CENTER);
                    }
                }
            });
            
            // Set column widths
            soapTagNameColumn.prefWidthProperty().bind(unmappedSoapTagsTable.widthProperty().multiply(0.25));
            soapTagValueColumn.prefWidthProperty().bind(unmappedSoapTagsTable.widthProperty().multiply(0.35));
            soapParentPathColumn.prefWidthProperty().bind(unmappedSoapTagsTable.widthProperty().multiply(0.25));
            soapLineNumberColumn.prefWidthProperty().bind(unmappedSoapTagsTable.widthProperty().multiply(0.15));
            
            // Add click handler
            unmappedSoapTagsTable.setRowFactory(tv -> {
                TableRow<XmlTag> row = new TableRow<>();
                row.setOnMouseClicked(event -> {
                    if (event.getClickCount() == 1 && !row.isEmpty()) {
                        XmlTag tag = row.getItem();
                        navigateToTag(tag, EditorType.SOAP_XML);
                    }
                });
                return row;
            });
        }
        
        // Setup Raw unmapped tags table
        if (unmappedRawTagsTable != null) {
            rawTagNameColumn.setCellValueFactory(new PropertyValueFactory<>("tagName"));
            rawTagValueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
            rawParentPathColumn.setCellValueFactory(new PropertyValueFactory<>("parentPath"));
            rawLineNumberColumn.setCellValueFactory(new PropertyValueFactory<>("lineNumber"));
            
            // Custom cell factory for value column to show "null" for empty values
            rawTagValueColumn.setCellFactory(column -> new TableCell<XmlTag, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else if (item.trim().isEmpty()) {
                        setText("null");
                        setStyle("-fx-text-fill: #888888; -fx-font-style: italic;");
                    } else {
                        setText(item);
                        setStyle("");
                    }
                }
            });
            
            // Custom cell factory for line number column to show "-" for unknown lines
            rawLineNumberColumn.setCellFactory(column -> new TableCell<XmlTag, Integer>() {
                @Override
                protected void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setAlignment(javafx.geometry.Pos.CENTER);
                    } else if (item == -1) {
                        setText("-");
                        setStyle("-fx-text-fill: #888888; -fx-font-style: italic; -fx-alignment: center;");
                        setAlignment(javafx.geometry.Pos.CENTER);
                    } else {
                        setText(String.valueOf(item));
                        setStyle("-fx-text-fill: #0066cc; -fx-font-weight: bold; -fx-alignment: center;");
                        setAlignment(javafx.geometry.Pos.CENTER);
                    }
                }
            });
            
            // Set column widths
            rawTagNameColumn.prefWidthProperty().bind(unmappedRawTagsTable.widthProperty().multiply(0.25));
            rawTagValueColumn.prefWidthProperty().bind(unmappedRawTagsTable.widthProperty().multiply(0.35));
            rawParentPathColumn.prefWidthProperty().bind(unmappedRawTagsTable.widthProperty().multiply(0.25));
            rawLineNumberColumn.prefWidthProperty().bind(unmappedRawTagsTable.widthProperty().multiply(0.15));
            
            // Add click handler
            unmappedRawTagsTable.setRowFactory(tv -> {
                TableRow<XmlTag> row = new TableRow<>();
                row.setOnMouseClicked(event -> {
                    if (event.getClickCount() == 1 && !row.isEmpty()) {
                        XmlTag tag = row.getItem();
                        navigateToTag(tag, EditorType.RAW_XML);
                    }
                });
                return row;
            });
        }
    }

    private void setupTabNavigation() {
        logger.debug("Setting up tab navigation");
        
        // Disable tab selection by clicking
        mainTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null && newTab.isDisable()) {
                Platform.runLater(() -> mainTabPane.getSelectionModel().select(oldTab));
            }
        });
    }

    private void setupEventHandlers() {
        logger.debug("Setting up event handlers");
        
        // Add editors to containers after FXML is loaded
        Platform.runLater(() -> {
            addEditorToContainer(rawXmlContainer, rawXmlEditor, "Raw XML");
            addEditorToContainer(soapXmlContainer, soapXmlEditor, "SOAP XML");
            addEditorToContainer(resultsContainer, resultXmlEditor, "Result XML");
        });
    }
    
    /**
     * Safely add editor to container, avoiding duplicates
     */
    private void addEditorToContainer(VBox container, CodeEditor editor, String editorName) {
        if (container != null && editor instanceof XmlCodeEditorImpl) {
            XmlCodeEditorImpl editorImpl = (XmlCodeEditorImpl) editor;
            
            // Check if editor is already added to avoid duplicates
            if (!container.getChildren().contains(editorImpl)) {
                try {
                    // Add at index 1 (after the toolbar)
                    if (container.getChildren().size() > 1) {
                        container.getChildren().add(1, editorImpl);
                    } else {
                        container.getChildren().add(editorImpl);
                    }
                    VBox.setVgrow(editorImpl, javafx.scene.layout.Priority.ALWAYS);
                    logger.debug("Successfully added {} editor to container", editorName);
                } catch (Exception e) {
                    logger.error("Failed to add {} editor to container", editorName, e);
                }
            } else {
                logger.debug("{} editor already exists in container", editorName);
            }
        }
    }

    @FXML
    private void handleLoadRawXml() {
        logger.debug("Handling load raw XML request");
        
        File file = fileOperations.showXmlFileChooser("Select Raw XML File", primaryStage);
        if (file != null) {
            try {
                String content = fileOperations.loadXmlFromFile(file);
                rawXmlEditor.setContent(content);
                updateStatus("Raw XML loaded successfully");
                logger.info("Raw XML loaded from file: {}", file.getAbsolutePath());
            } catch (Exception e) {
                logger.error("Error loading raw XML file", e);
                alertService.showErrorAlert("Error loading file", e.getMessage());
            }
        }
    }

    @FXML
    private void handleNextToSoap() {
        logger.debug("Handling next to SOAP request");
        
        String xmlContent = rawXmlEditor.getTextContent().trim();
        
        if (!applicationService.validateXmlForProcessing(xmlContent, "Raw XML")) {
            alertService.showWarningAlert("Raw XML Required", "Please enter or load valid raw XML content first.");
            return;
        }
        
        soapXmlTab.setDisable(false);
        mainTabPane.getSelectionModel().select(soapXmlTab);
        updateStatus("Ready to enter SOAP XML template");
        logger.info("Navigated to SOAP XML tab");
    }

    @FXML
    private void handleLoadSoapXml() {
        logger.debug("Handling load SOAP XML request");
        
        File file = fileOperations.showXmlFileChooser("Select SOAP XML Template", primaryStage);
        if (file != null) {
            try {
                String content = fileOperations.loadXmlFromFile(file);
                soapXmlEditor.setContent(content);
                updateStatus("SOAP XML template loaded successfully");
                logger.info("SOAP XML loaded from file: {}", file.getAbsolutePath());
            } catch (Exception e) {
                logger.error("Error loading SOAP XML file", e);
                alertService.showErrorAlert("Error loading file", e.getMessage());
            }
        }
    }

    @FXML
    private void handleProcessXml() {
        logger.info("Starting XML processing");
        
        String soapContent = soapXmlEditor.getTextContent().trim();
        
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
                    rawXmlEditor.getTextContent(),
                    soapXmlEditor.getTextContent()
                );
            }
        };
        
        task.setOnSucceeded(e -> {
            XmlProcessingResult result = task.getValue();
            displayResults(result);
            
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

    @FXML
    private void handleBackToRaw() {
        logger.debug("Navigating back to raw XML tab");
        mainTabPane.getSelectionModel().select(rawXmlTab);
    }

    @FXML
    private void handleFormatRawXml() {
        logger.debug("Formatting raw XML");
        if (rawXmlEditor instanceof XmlCodeEditorImpl) {
            ((XmlCodeEditorImpl) rawXmlEditor).formatXmlInEditor();
            updateStatus("Raw XML formatted");
        }
    }

    @FXML
    private void handleFormatSoapXml() {
        logger.debug("Formatting SOAP XML");
        if (soapXmlEditor instanceof XmlCodeEditorImpl) {
            ((XmlCodeEditorImpl) soapXmlEditor).formatXmlInEditor();
            updateStatus("SOAP XML formatted");
        }
    }

    @FXML
    private void handleCopyResultXml() {
        logger.debug("Copying result XML to clipboard");
        
        try {
            String xmlContent = resultXmlEditor.getTextContent();
            if (xmlContent == null || xmlContent.trim().isEmpty()) {
                alertService.showWarningAlert("Copy Failed", "There is no XML content in the result editor to copy.");
                return;
            }
            
            // Copy to system clipboard
            javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
            javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
            content.putString(xmlContent);
            clipboard.setContent(content);
            
            updateStatus("XML content copied to clipboard (" + xmlContent.length() + " characters)");
            
            // Show brief success feedback
            Platform.runLater(() -> {
                String originalText = copyResultXmlButton.getText();
                copyResultXmlButton.setText("✓ Copied!");
                copyResultXmlButton.setDisable(true);
                
                // Reset button after 2 seconds
                javafx.animation.Timeline timeline = new javafx.animation.Timeline(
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

    @FXML
    private void handleEditResultXml() {
        logger.debug("Toggling result XML edit mode");
        
        boolean isEditable = resultXmlEditor.isEditable();
        resultXmlEditor.setEditable(!isEditable);
        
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

    @FXML
    private void handleFormatResultXml() {
        logger.debug("Formatting result XML");
        if (resultXmlEditor instanceof XmlCodeEditorImpl) {
            ((XmlCodeEditorImpl) resultXmlEditor).formatXmlInEditor();
            updateStatus("Result XML formatted");
        }
    }

    @Override
    public void updateStatus(String message) {
        logger.debug("Updating status: {}", message);
        Platform.runLater(() -> statusLabel.setText(message));
    }

    @Override
    public void showErrorAlert(String title, String message) {
        alertService.showErrorAlert(title, message);
    }

    @Override
    public void showWarningAlert(String title, String message) {
        alertService.showWarningAlert(title, message);
    }

    @Override
    public void showInfoAlert(String title, String message) {
        alertService.showInfoAlert(title, message);
    }

    @Override
    public void displayResults(XmlProcessingResult result) {
        logger.info("Displaying processing results");
        
        // Display processed XML
        resultXmlEditor.setContent(result.getProcessedXml());
        
        // Ensure result editor is read-only initially
        resultXmlEditor.setEditable(false);
        editResultXmlButton.setText("Edit XML");
        editResultXmlButton.getStyleClass().remove("primary-button");
        if (!editResultXmlButton.getStyleClass().contains("secondary-button")) {
            editResultXmlButton.getStyleClass().add("secondary-button");
        }
        
        // Display unmapped SOAP tags
        if (unmappedSoapTagsTable != null) {
            ObservableList<XmlTag> unmappedSoapTags = FXCollections.observableArrayList(result.getUnmappedSoapTags());
            unmappedSoapTagsTable.setItems(unmappedSoapTags);
        }
        
        // Display unmapped Raw tags
        if (unmappedRawTagsTable != null) {
            ObservableList<XmlTag> unmappedRawTags = FXCollections.observableArrayList(result.getUnmappedRawTags());
            unmappedRawTagsTable.setItems(unmappedRawTags);
        }
        
        // Update statistics
        String stats = String.format(
            "Total Tags: %d | Mapped: %d | Unmapped SOAP: %d | Unmapped Raw: %d",
            result.getTotalTagsProcessed(),
            result.getMappedTagsCount(),
            result.getUnmappedSoapTagsCount(),
            result.getUnmappedRawTagsCount()
        );
        mappingStatsLabel.setText(stats);
        
        // Update individual section statistics
        if (unmappedSoapStatsLabel != null) {
            unmappedSoapStatsLabel.setText(String.format(
                "Tags in SOAP XML not found in Raw XML (%d tags)", 
                result.getUnmappedSoapTagsCount()
            ));
        }
        
        if (unmappedRawStatsLabel != null) {
            unmappedRawStatsLabel.setText(String.format(
                "Tags in Raw XML not found in SOAP XML (%d tags)", 
                result.getUnmappedRawTagsCount()
            ));
        }
        
        logger.debug("Results displayed successfully");
    }

    @Override
    public void navigateToTag(XmlTag tag, EditorType editorType) {
        logger.debug("Navigating to tag '{}' in {} editor", tag.getTagName(), editorType);
        
        CodeEditor editor;
        String editorName;
        Tab targetTab;
        
        switch (editorType) {
            case RAW_XML:
                editor = rawXmlEditor;
                editorName = "Raw XML";
                targetTab = rawXmlTab;
                break;
            case SOAP_XML:
                editor = soapXmlEditor;
                editorName = "SOAP XML";
                targetTab = soapXmlTab;
                break;
            case RESULT_XML:
                editor = resultXmlEditor;
                editorName = "Result XML";
                targetTab = resultsTab;
                break;
            default:
                logger.warn("Unknown editor type: {}", editorType);
                return;
        }
        
        // Navigate to the appropriate tab first
        mainTabPane.getSelectionModel().select(targetTab);
        
        // Navigate to the tag in the editor
        navigationService.navigateToTagInEditor(tag, editor, editorName);
        
        updateStatus("Navigated to <" + tag.getTagName() + "> in " + editorName);
    }

    @Override
    public void setProcessingState(boolean processing) {
        logger.debug("Setting processing state: {}", processing);
        
        Platform.runLater(() -> {
            progressBar.setVisible(processing);
            processXmlButton.setDisable(processing);
            
            if (processing) {
                updateStatus("Processing XML mapping...");
            }
        });
    }
    
    /**
     * Cleanup resources when the controller is destroyed
     */
    public void cleanup() {
        logger.info("Cleaning up Main Controller resources");
        
        if (rawXmlEditor != null) {
            rawXmlEditor.shutdown();
        }
        if (soapXmlEditor != null) {
            soapXmlEditor.shutdown();
        }
        if (resultXmlEditor != null) {
            resultXmlEditor.shutdown();
        }
        
        if (applicationService != null) {
            applicationService.shutdown();
        }
        
        logger.info("Main Controller cleanup completed");
    }
}
