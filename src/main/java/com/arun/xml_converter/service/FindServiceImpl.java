package com.arun.xml_converter.service;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.AlertService;
import com.arun.xml_converter.interfaces.CodeEditor;
import com.arun.xml_converter.interfaces.EditorManager;
import com.arun.xml_converter.interfaces.FindService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Implementation of FindService for search functionality in XML editors
 * Provides comprehensive find/replace capabilities with regex support
 */
@Service
public class FindServiceImpl implements FindService {
    
    private static final Logger logger = LoggingConfig.getLogger(FindServiceImpl.class);
    
    @Autowired
    private EditorManager editorManager;
    
    @Autowired
    private AlertService alertService;
    
    private Stage findDialog;
    private TextField searchField;
    private TextField replaceField;
    private CheckBox matchCaseCheckBox;
    private CheckBox wholeWordCheckBox;
    private CheckBox useRegexCheckBox;
    private Label statusLabel;
    private EditorManager.EditorType activeEditorType = EditorManager.EditorType.RAW_XML;
    private int lastSearchPosition = 0;
    
    @Override
    public void showFindDialog(Stage primaryStage) {
        logger.debug("Showing find dialog");
        
        if (findDialog != null && findDialog.isShowing()) {
            findDialog.toFront();
            searchField.requestFocus();
            return;
        }
        
        createFindDialog(primaryStage);
        findDialog.show();
        
        // Focus on search field and select any existing text
        Platform.runLater(() -> {
            searchField.requestFocus();
            searchField.selectAll();
        });
    }
    
    private void createFindDialog(Stage primaryStage) {
        findDialog = new Stage();
        findDialog.initModality(Modality.NONE);
        findDialog.initStyle(StageStyle.DECORATED);
        findDialog.setTitle("Find and Replace");
        findDialog.setResizable(false);
        
        // Create main layout
        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new Insets(15));
        mainLayout.setStyle("-fx-background-color: #f8f9fa;");
        
        // Create search section
        GridPane searchGrid = new GridPane();
        searchGrid.setHgap(10);
        searchGrid.setVgap(8);
        searchGrid.setAlignment(Pos.CENTER_LEFT);
        
        // Search field
        Label findLabel = new Label("Find:");
        findLabel.setMinWidth(60);
        searchField = new TextField();
        searchField.setPrefWidth(300);
        searchField.setPromptText("Enter search term...");
        
        // Replace field
        Label replaceLabel = new Label("Replace:");
        replaceLabel.setMinWidth(60);
        replaceField = new TextField();
        replaceField.setPrefWidth(300);
        replaceField.setPromptText("Enter replacement text...");
        
        searchGrid.add(findLabel, 0, 0);
        searchGrid.add(searchField, 1, 0);
        searchGrid.add(replaceLabel, 0, 1);
        searchGrid.add(replaceField, 1, 1);
        
        // Options section
        HBox optionsBox = new HBox(15);
        optionsBox.setAlignment(Pos.CENTER_LEFT);
        
        matchCaseCheckBox = new CheckBox("Match case");
        wholeWordCheckBox = new CheckBox("Whole word");
        useRegexCheckBox = new CheckBox("Regular expression");
        
        optionsBox.getChildren().addAll(matchCaseCheckBox, wholeWordCheckBox, useRegexCheckBox);
        
        // Buttons section
        HBox buttonBox = new HBox(8);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button findNextButton = new Button("Find Next");
        Button findPrevButton = new Button("Find Previous");
        Button replaceButton = new Button("Replace");
        Button replaceAllButton = new Button("Replace All");
        Button countButton = new Button("Count");
        Button closeButton = new Button("Close");
        
        // Style the close button with rounded corners
        closeButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-background-radius: 8px; -fx-border-radius: 8px;");
        
        buttonBox.getChildren().addAll(findNextButton, findPrevButton, replaceButton, 
                                      replaceAllButton, countButton, closeButton);
        
        // Status label
        statusLabel = new Label("Ready");
        statusLabel.setStyle("-fx-text-fill: #666666; -fx-font-size: 11px;");
        
        // Add all sections to main layout
        mainLayout.getChildren().addAll(searchGrid, optionsBox, buttonBox, statusLabel);
        
        // Create scene and set up dialog
        Scene scene = new Scene(mainLayout);
        
        // Add CSS for rounded close button
        scene.getStylesheets().add("data:text/css," +
            ".dialog-pane .button:hover { " +
                "-fx-background-radius: 6px; " +
                "-fx-border-radius: 6px; " +
            "} " +
            ".dialog-pane .titled-pane > .title { " +
                "-fx-background-radius: 6px 6px 0 0; " +
            "} " +
            ".stage .decorated-root .window-header .window-buttons .window-close-button { " +
                "-fx-background-radius: 6px; " +
                "-fx-border-radius: 6px; " +
            "}");
        
        findDialog.setScene(scene);
        
        // Event handlers (after scene is set)
        setupEventHandlers(findNextButton, findPrevButton, replaceButton, 
                          replaceAllButton, countButton, closeButton);
        
        // Position dialog relative to primary stage
        if (primaryStage != null) {
            findDialog.setX(primaryStage.getX() + 50);
            findDialog.setY(primaryStage.getY() + 50);
        }
        
        logger.debug("Find dialog created successfully");
    }
    
    private void setupEventHandlers(Button findNextButton, Button findPrevButton, 
                                   Button replaceButton, Button replaceAllButton, 
                                   Button countButton, Button closeButton) {
        
        // Find Next
        findNextButton.setOnAction(e -> {
            String searchTerm = searchField.getText();
            if (!searchTerm.isEmpty()) {
                boolean found = findNext(searchTerm, matchCaseCheckBox.isSelected(), 
                                       wholeWordCheckBox.isSelected(), useRegexCheckBox.isSelected());
                updateStatus(found ? "Found" : "Not found");
            }
        });
        
        // Find Previous
        findPrevButton.setOnAction(e -> {
            String searchTerm = searchField.getText();
            if (!searchTerm.isEmpty()) {
                boolean found = findPrevious(searchTerm, matchCaseCheckBox.isSelected(), 
                                           wholeWordCheckBox.isSelected(), useRegexCheckBox.isSelected());
                updateStatus(found ? "Found" : "Not found");
            }
        });
        
        // Replace
        replaceButton.setOnAction(e -> {
            String replacementText = replaceField.getText();
            boolean replaced = replace(replacementText);
            updateStatus(replaced ? "Replaced" : "Nothing to replace");
        });
        
        // Replace All
        replaceAllButton.setOnAction(e -> {
            String searchTerm = searchField.getText();
            String replacementText = replaceField.getText();
            if (!searchTerm.isEmpty()) {
                int count = replaceAll(searchTerm, replacementText, matchCaseCheckBox.isSelected(), 
                                     wholeWordCheckBox.isSelected(), useRegexCheckBox.isSelected());
                updateStatus(count + " replacements made");
            }
        });
        
        // Count
        countButton.setOnAction(e -> {
            String searchTerm = searchField.getText();
            if (!searchTerm.isEmpty()) {
                int count = countOccurrences(searchTerm, matchCaseCheckBox.isSelected(), 
                                           wholeWordCheckBox.isSelected(), useRegexCheckBox.isSelected());
                updateStatus(count + " occurrences found");
            }
        });
        
        // Close
        closeButton.setOnAction(e -> closeFindDialog());
        
        // Keyboard shortcuts
        searchField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                findNextButton.fire();
            } else if (e.getCode() == KeyCode.ESCAPE) {
                closeFindDialog();
            }
        });
        
        // Close dialog on Escape
        findDialog.getScene().setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                closeFindDialog();
            }
        });
    }
    
    @Override
    public boolean findNext(String searchTerm, boolean matchCase, boolean wholeWord, boolean useRegex) {
        CodeEditor activeEditor = getActiveEditor();
        if (activeEditor == null || searchTerm.isEmpty()) {
            return false;
        }
        
        try {
            String content = activeEditor.getTextContent();
            if (content == null || content.isEmpty()) {
                return false;
            }
            
            Pattern pattern = createSearchPattern(searchTerm, matchCase, wholeWord, useRegex);
            Matcher matcher = pattern.matcher(content);
            
            // Find next occurrence after current position
            if (matcher.find(lastSearchPosition)) {
                highlightMatch(activeEditor, matcher.start(), matcher.end());
                lastSearchPosition = matcher.end();
                return true;
            } else {
                // Wrap around to beginning
                if (matcher.find(0)) {
                    highlightMatch(activeEditor, matcher.start(), matcher.end());
                    lastSearchPosition = matcher.end();
                    return true;
                }
            }
            
        } catch (PatternSyntaxException e) {
            updateStatus("Invalid regular expression: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Error during find next", e);
            updateStatus("Search error: " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public boolean findPrevious(String searchTerm, boolean matchCase, boolean wholeWord, boolean useRegex) {
        CodeEditor activeEditor = getActiveEditor();
        if (activeEditor == null || searchTerm.isEmpty()) {
            return false;
        }
        
        try {
            String content = activeEditor.getTextContent();
            if (content == null || content.isEmpty()) {
                return false;
            }
            
            Pattern pattern = createSearchPattern(searchTerm, matchCase, wholeWord, useRegex);
            Matcher matcher = pattern.matcher(content);
            
            int foundStart = -1;
            int foundEnd = -1;
            
            // Find all matches before current position
            while (matcher.find() && matcher.start() < lastSearchPosition) {
                foundStart = matcher.start();
                foundEnd = matcher.end();
            }
            
            if (foundStart != -1) {
                highlightMatch(activeEditor, foundStart, foundEnd);
                lastSearchPosition = foundStart;
                return true;
            } else {
                // Wrap around to end
                matcher.reset();
                while (matcher.find()) {
                    foundStart = matcher.start();
                    foundEnd = matcher.end();
                }
                
                if (foundStart != -1) {
                    highlightMatch(activeEditor, foundStart, foundEnd);
                    lastSearchPosition = foundStart;
                    return true;
                }
            }
            
        } catch (PatternSyntaxException e) {
            updateStatus("Invalid regular expression: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Error during find previous", e);
            updateStatus("Search error: " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public boolean replace(String replacementText) {
        CodeEditor activeEditor = getActiveEditor();
        if (activeEditor == null) {
            return false;
        }
        
        try {
            // Get current selection
            String selectedText = activeEditor.getSelectedText();
            if (selectedText != null && !selectedText.isEmpty()) {
                activeEditor.replaceSelection(replacementText);
                return true;
            }
        } catch (Exception e) {
            logger.error("Error during replace", e);
            updateStatus("Replace error: " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public int replaceAll(String searchTerm, String replacementText, boolean matchCase, boolean wholeWord, boolean useRegex) {
        CodeEditor activeEditor = getActiveEditor();
        if (activeEditor == null || searchTerm.isEmpty()) {
            return 0;
        }
        
        try {
            String content = activeEditor.getTextContent();
            if (content == null || content.isEmpty()) {
                return 0;
            }
            
            Pattern pattern = createSearchPattern(searchTerm, matchCase, wholeWord, useRegex);
            Matcher matcher = pattern.matcher(content);
            
            StringBuffer result = new StringBuffer();
            int count = 0;
            
            while (matcher.find()) {
                matcher.appendReplacement(result, replacementText);
                count++;
            }
            matcher.appendTail(result);
            
            if (count > 0) {
                activeEditor.setContent(result.toString());
            }
            
            return count;
            
        } catch (PatternSyntaxException e) {
            updateStatus("Invalid regular expression: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Error during replace all", e);
            updateStatus("Replace all error: " + e.getMessage());
        }
        
        return 0;
    }
    
    @Override
    public int countOccurrences(String searchTerm, boolean matchCase, boolean wholeWord, boolean useRegex) {
        CodeEditor activeEditor = getActiveEditor();
        if (activeEditor == null || searchTerm.isEmpty()) {
            return 0;
        }
        
        try {
            String content = activeEditor.getTextContent();
            if (content == null || content.isEmpty()) {
                return 0;
            }
            
            Pattern pattern = createSearchPattern(searchTerm, matchCase, wholeWord, useRegex);
            Matcher matcher = pattern.matcher(content);
            
            int count = 0;
            while (matcher.find()) {
                count++;
            }
            
            return count;
            
        } catch (PatternSyntaxException e) {
            updateStatus("Invalid regular expression: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Error during count occurrences", e);
            updateStatus("Count error: " + e.getMessage());
        }
        
        return 0;
    }
    
    @Override
    public void setActiveEditor(EditorManager.EditorType editorType) {
        this.activeEditorType = editorType;
        this.lastSearchPosition = 0; // Reset search position when switching editors
        logger.debug("Active editor set to: {}", editorType);
    }
    
    @Override
    public void closeFindDialog() {
        if (findDialog != null && findDialog.isShowing()) {
            findDialog.close();
            logger.debug("Find dialog closed");
        }
    }
    
    private CodeEditor getActiveEditor() {
        if (editorManager == null) {
            return null;
        }
        
        switch (activeEditorType) {
            case RAW_XML:
                return editorManager.getRawXmlEditor();
            case SOAP_XML:
                return editorManager.getSoapXmlEditor();
            case RESULT_XML:
                return editorManager.getResultXmlEditor();
            default:
                return editorManager.getRawXmlEditor();
        }
    }
    
    private Pattern createSearchPattern(String searchTerm, boolean matchCase, boolean wholeWord, boolean useRegex) {
        String pattern = searchTerm;
        
        if (!useRegex) {
            // Escape special regex characters if not using regex
            pattern = Pattern.quote(searchTerm);
        }
        
        if (wholeWord) {
            pattern = "\\b" + pattern + "\\b";
        }
        
        int flags = matchCase ? 0 : Pattern.CASE_INSENSITIVE;
        return Pattern.compile(pattern, flags);
    }
    
    private void highlightMatch(CodeEditor editor, int start, int end) {
        try {
            editor.selectRange(start, end);
            editor.requestFocus();
        } catch (Exception e) {
            logger.error("Error highlighting match", e);
        }
    }
    
    private void updateStatus(String message) {
        if (statusLabel != null) {
            Platform.runLater(() -> statusLabel.setText(message));
        }
        logger.debug("Find status: {}", message);
    }
}
