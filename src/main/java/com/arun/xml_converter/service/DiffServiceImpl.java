package com.arun.xml_converter.service;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Implementation of DiffService for XML comparison functionality
 * Provides Git-like side-by-side diff visualization
 */
@Service
public class DiffServiceImpl implements DiffService {
    
    private static final Logger logger = LoggingConfig.getLogger(DiffServiceImpl.class);
    
    private Stage diffDialog;
    
    @Autowired
    private DiffAlgorithm diffAlgorithm;
    
    @Autowired
    private DiffUIFactory diffUIFactory;
    
    @Autowired
    private DiffRenderer diffRenderer;
    
    // Diff colors for CSS
    private static final String ADDED_LINE_COLOR = "#d4edda";      // Light green
    private static final String REMOVED_LINE_COLOR = "#f8d7da";    // Light red
    private static final String MODIFIED_LINE_COLOR = "#fff3cd";   // Light yellow
    private static final String UNCHANGED_LINE_COLOR = "#ffffff";  // White
    
    @Override
    public void showDiffDialog(Stage primaryStage, String leftTitle, String leftContent, 
                              String rightTitle, String rightContent) {
        logger.debug("Showing diff dialog: {} vs {}", leftTitle, rightTitle);
        
        // Close existing dialog if open to allow refresh
        if (diffDialog != null && diffDialog.isShowing()) {
            logger.debug("Closing existing diff dialog to refresh with new content");
            diffDialog.close();
        }
        
        // Always create a new dialog for fresh comparison
        createDiffDialog(primaryStage, leftTitle, leftContent, rightTitle, rightContent);
        diffDialog.show();
        
        // Generate and display diff
        Platform.runLater(() -> {
            generateAndDisplayDiff(leftContent, rightContent);
        });
    }
    
    private void createDiffDialog(Stage primaryStage, String leftTitle, String leftContent, 
                                 String rightTitle, String rightContent) {
        diffDialog = new Stage();
        diffDialog.initModality(Modality.NONE);
        diffDialog.initStyle(StageStyle.DECORATED);
        diffDialog.setTitle("XML Diff Comparison");
        diffDialog.setWidth(1200);
        diffDialog.setHeight(800);
        
        // Create main layout
        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new Insets(15));
        mainLayout.setStyle("-fx-background-color: #f8f9fa;");
        
        // Create UI components using factory
        HBox headerBox = diffUIFactory.createHeader(leftTitle, rightTitle);
        var diffSplitPane = diffUIFactory.createDiffContent();
        HBox buttonBox = diffUIFactory.createButtonBar();
        
        // Set up close button event handler
        Button closeButton = (Button) buttonBox.getChildren().get(0);
        closeButton.setOnAction(e -> closeDiffDialog());
        
        // Add all sections to main layout
        mainLayout.getChildren().addAll(headerBox, diffSplitPane, buttonBox);
        VBox.setVgrow(diffSplitPane, Priority.ALWAYS);
        
        // Create scene and set up dialog
        Scene scene = new Scene(mainLayout);
        
        // Add CSS styles for diff highlighting
        scene.getStylesheets().add("data:text/css," +
            ".diff-added { -fx-background-color: " + ADDED_LINE_COLOR + "; } " +
            ".diff-removed { -fx-background-color: " + REMOVED_LINE_COLOR + "; } " +
            ".diff-modified { -fx-background-color: " + MODIFIED_LINE_COLOR + "; } " +
            ".diff-unchanged { -fx-background-color: " + UNCHANGED_LINE_COLOR + "; }");
        
        diffDialog.setScene(scene);
        
        // Position dialog relative to primary stage
        if (primaryStage != null) {
            diffDialog.setX(primaryStage.getX() + 100);
            diffDialog.setY(primaryStage.getY() + 50);
        }
        
        // Close dialog on Escape
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                closeDiffDialog();
            }
        });
        
        logger.debug("Diff dialog created successfully");
    }
    
    
    private void generateAndDisplayDiff(String leftContent, String rightContent) {
        logger.debug("Generating diff between contents");
        
        try {
            // Split content into lines
            String[] leftLines = leftContent.split("\n");
            String[] rightLines = rightContent.split("\n");
            
            // Generate diff using algorithm
            var diffResult = diffAlgorithm.generateDiff(leftLines, rightLines);
            
            // Set up line number factories with diff symbols
            var leftCodeArea = diffUIFactory.getLeftCodeArea();
            var rightCodeArea = diffUIFactory.getRightCodeArea();
            
            leftCodeArea.setParagraphGraphicFactory(diffUIFactory.createLeftLineNumberFactory(diffResult));
            rightCodeArea.setParagraphGraphicFactory(diffUIFactory.createRightLineNumberFactory(diffResult));
            
            // Apply diff to code areas using renderer
            diffRenderer.applyDiffToCodeAreas(diffResult, leftCodeArea, rightCodeArea);
            
            // Update statistics
            DiffStats stats = generateDiffStats(leftContent, rightContent);
            diffUIFactory.updateStatsDisplay(stats);
            
        } catch (Exception e) {
            logger.error("Error generating diff", e);
            diffUIFactory.updateStatsDisplay(new DiffStats(0, 0, 0, 0, 0));
        }
    }
    
    
    
    @Override
    public DiffStats generateDiffStats(String leftContent, String rightContent) {
        String[] leftLines = leftContent.split("\n");
        String[] rightLines = rightContent.split("\n");
        
        var diffLines = diffAlgorithm.generateDiff(leftLines, rightLines);
        
        int added = 0, removed = 0, modified = 0, unchanged = 0;
        
        for (var line : diffLines) {
            switch (line.type) {
                case ADDED:
                    added++;
                    break;
                case REMOVED:
                    removed++;
                    break;
                case MODIFIED:
                    modified++;
                    break;
                case UNCHANGED:
                    unchanged++;
                    break;
            }
        }
        
        return new DiffStats(diffLines.size(), added, removed, modified, unchanged);
    }
    
    
    @Override
    public void closeDiffDialog() {
        if (diffDialog != null && diffDialog.isShowing()) {
            diffDialog.close();
            logger.debug("Diff dialog closed");
        }
    }
    
}
