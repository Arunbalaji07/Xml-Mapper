package com.arun.xml_converter.ui;

import com.arun.xml_converter.interfaces.DiffAlgorithm;
import com.arun.xml_converter.interfaces.DiffService;
import com.arun.xml_converter.interfaces.DiffUIFactory;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.fxmisc.richtext.CodeArea;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.IntFunction;

/**
 * Implementation of DiffUIFactory for creating diff UI components
 * Handles all UI creation and styling logic
 */
@Component
public class DiffUIFactoryImpl implements DiffUIFactory {
    
    private CodeArea leftCodeArea;
    private CodeArea rightCodeArea;
    private Label statsLabel;
    
    @Override
    public HBox createHeader(String leftTitle, String rightTitle) {
        // Create title bar
        HBox titleBox = new HBox(20);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(10, 15, 5, 15));
        titleBox.setStyle("-fx-background-color: #f8f9fa;");
        
        // Left title
        Label leftTitleLabel = new Label(leftTitle);
        leftTitleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #495057;");
        
        // VS separator
        Label vsLabel = new Label("⟷");
        vsLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: #6c757d;");
        
        // Right title
        Label rightTitleLabel = new Label(rightTitle);
        rightTitleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #495057;");
        
        Region spacer1 = new Region();
        Region spacer2 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);
        HBox.setHgrow(spacer2, Priority.ALWAYS);
        
        titleBox.getChildren().addAll(leftTitleLabel, spacer1, vsLabel, spacer2, rightTitleLabel);
        
        // Create stats bar similar to Processing Results with outline
        statsLabel = new Label("Analyzing differences...");
        statsLabel.setStyle(
            "-fx-background-color: #d1ecf1; " +
            "-fx-border-color: #17a2b8; " +
            "-fx-border-width: 2px; " +
            "-fx-border-radius: 6px; " +
            "-fx-background-radius: 4px; " +
            "-fx-padding: 10px 15px; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: #0c5460; " +
            "-fx-alignment: center; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 2, 0, 0, 1);"
        );
        statsLabel.setMaxWidth(Double.MAX_VALUE);
        
        // Create main container
        VBox headerContainer = new VBox(8);
        headerContainer.getChildren().addAll(titleBox, statsLabel);
        
        HBox container = new HBox();
        container.getChildren().add(headerContainer);
        HBox.setHgrow(headerContainer, Priority.ALWAYS);
        
        return container;
    }
    
    @Override
    public SplitPane createDiffContent() {
        SplitPane splitPane = new SplitPane();
        splitPane.setOrientation(Orientation.HORIZONTAL);
        splitPane.setDividerPositions(0.5);
        
        // Create left code area
        leftCodeArea = new CodeArea();
        leftCodeArea.setEditable(false);
        leftCodeArea.setStyle("-fx-font-family: 'Consolas', 'Monaco', monospace; -fx-font-size: 12px;");
        
        // Create right code area
        rightCodeArea = new CodeArea();
        rightCodeArea.setEditable(false);
        rightCodeArea.setStyle("-fx-font-family: 'Consolas', 'Monaco', monospace; -fx-font-size: 12px;");
        
        // Wrap in scroll panes
        ScrollPane leftScrollPane = new ScrollPane(leftCodeArea);
        ScrollPane rightScrollPane = new ScrollPane(rightCodeArea);
        
        leftScrollPane.setFitToWidth(true);
        leftScrollPane.setFitToHeight(true);
        rightScrollPane.setFitToWidth(true);
        rightScrollPane.setFitToHeight(true);
        
        // Synchronize scrolling
        synchronizeScrolling(leftScrollPane, rightScrollPane);
        
        splitPane.getItems().addAll(leftScrollPane, rightScrollPane);
        
        return splitPane;
    }
    
    @Override
    public HBox createButtonBar() {
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));
        
        Button closeButton = new Button("Close");
        
        // Style button
        closeButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-background-radius: 6px; -fx-border-radius: 6px;");
        
        // Event handler will be set by the service
        buttonBox.getChildren().add(closeButton);
        
        return buttonBox;
    }
    
    @Override
    public IntFunction<Node> createLeftLineNumberFactory(List<DiffAlgorithm.DiffLine> diffLines) {
        return lineNumber -> {
            HBox container = new HBox(2);
            container.setAlignment(Pos.CENTER_RIGHT);
            
            // Create diff symbol
            Text symbolText = new Text();
            symbolText.setStyle("-fx-font-family: 'Consolas', 'Monaco', monospace; -fx-font-size: 18px; -fx-font-weight: 900;");
            
            // Create line number
            Text lineText = new Text();
            lineText.setStyle("-fx-font-family: 'Consolas', 'Monaco', monospace; -fx-font-size: 11px; -fx-fill: #666666;");
            lineText.setText(String.valueOf(lineNumber + 1));
            
            if (diffLines != null && lineNumber < diffLines.size()) {
                DiffAlgorithm.DiffLine diffLine = diffLines.get(lineNumber);
                String symbol = getDiffSymbol(diffLine.type, true); // true for left side
                symbolText.setText(symbol);
                
                // Color the symbol based on diff type
                String color = getDiffSymbolColor(diffLine.type);
                symbolText.setStyle(symbolText.getStyle() + "; -fx-fill: " + color + ";");
            } else {
                symbolText.setText(" ");
            }
            
            // Set fixed widths for alignment
            symbolText.setWrappingWidth(12);
            lineText.setWrappingWidth(30);
            
            container.getChildren().addAll(symbolText, lineText);
            return container;
        };
    }
    
    @Override
    public IntFunction<Node> createRightLineNumberFactory(List<DiffAlgorithm.DiffLine> diffLines) {
        return lineNumber -> {
            HBox container = new HBox(2);
            container.setAlignment(Pos.CENTER_RIGHT);
            
            // Create diff symbol
            Text symbolText = new Text();
            symbolText.setStyle("-fx-font-family: 'Consolas', 'Monaco', monospace; -fx-font-size: 18px; -fx-font-weight: 900;");
            
            // Create line number
            Text lineText = new Text();
            lineText.setStyle("-fx-font-family: 'Consolas', 'Monaco', monospace; -fx-font-size: 11px; -fx-fill: #666666;");
            lineText.setText(String.valueOf(lineNumber + 1));
            
            if (diffLines != null && lineNumber < diffLines.size()) {
                DiffAlgorithm.DiffLine diffLine = diffLines.get(lineNumber);
                String symbol = getDiffSymbol(diffLine.type, false); // false for right side
                symbolText.setText(symbol);
                
                // Color the symbol based on diff type
                String color = getDiffSymbolColor(diffLine.type);
                symbolText.setStyle(symbolText.getStyle() + "; -fx-fill: " + color + ";");
            } else {
                symbolText.setText(" ");
            }
            
            // Set fixed widths for alignment
            symbolText.setWrappingWidth(12);
            lineText.setWrappingWidth(30);
            
            container.getChildren().addAll(symbolText, lineText);
            return container;
        };
    }
    
    @Override
    public CodeArea getLeftCodeArea() {
        return leftCodeArea;
    }
    
    @Override
    public CodeArea getRightCodeArea() {
        return rightCodeArea;
    }
    
    @Override
    public void updateStatsDisplay(DiffService.DiffStats stats) {
        // Calculate percentages
        double unchangedPercentage = stats.getTotalLines() > 0 ? (double) stats.getUnchangedLines() / stats.getTotalLines() * 100 : 0;
        double modifiedPercentage = stats.getTotalLines() > 0 ? (double) stats.getModifiedLines() / stats.getTotalLines() * 100 : 0;
        double addedPercentage = stats.getTotalLines() > 0 ? (double) stats.getAddedLines() / stats.getTotalLines() * 100 : 0;
        double removedPercentage = stats.getTotalLines() > 0 ? (double) stats.getRemovedLines() / stats.getTotalLines() * 100 : 0;
        
        // Create success rating based on unchanged percentage
        String successRating = unchangedPercentage >= 80 ? "Excellent" :
                              unchangedPercentage >= 60 ? "Good" :
                              unchangedPercentage >= 40 ? "Fair" : "Poor";
        
        // Format similar to Processing Results mapping statistics
        String statsText = String.format(
            "Comparison Statistics: %d/%d lines unchanged (%.1f%% - %s) | Modified: %d (%.1f%%) | Added: %d (%.1f%%) | Removed: %d (%.1f%%) | Total Lines: %d | Change Rate: %.1f%%",
            stats.getUnchangedLines(), stats.getTotalLines(), unchangedPercentage, successRating,
            stats.getModifiedLines(), modifiedPercentage,
            stats.getAddedLines(), addedPercentage,
            stats.getRemovedLines(), removedPercentage,
            stats.getTotalLines(), stats.getChangePercentage()
        );
        
        Platform.runLater(() -> {
            statsLabel.setText(statsText);
            // Update styling based on success rate similar to Processing Results
            setDynamicStatsColor(unchangedPercentage, successRating);
        });
    }
    
    /**
     * Set dynamic color for statistics label based on success rate
     */
    private void setDynamicStatsColor(double percentage, String rating) {
        String backgroundColor;
        String borderColor;
        String textColor;
        
        // Define colors based on success rate similar to Processing Results
        if (percentage >= 80) {
            // Excellent - Green with prominent outline
            backgroundColor = "#d4edda";
            borderColor = "#28a745";
            textColor = "#155724";
        } else if (percentage >= 60) {
            // Good - Blue with prominent outline
            backgroundColor = "#d1ecf1";
            borderColor = "#17a2b8";
            textColor = "#0c5460";
        } else if (percentage >= 40) {
            // Fair - Yellow with prominent outline
            backgroundColor = "#fff3cd";
            borderColor = "#ffc107";
            textColor = "#856404";
        } else {
            // Poor - Red with prominent outline
            backgroundColor = "#f8d7da";
            borderColor = "#dc3545";
            textColor = "#721c24";
        }
        
        Platform.runLater(() -> {
            statsLabel.setStyle(
                "-fx-background-color: " + backgroundColor + "; " +
                "-fx-border-color: " + borderColor + "; " +
                "-fx-border-width: 2px; " +
                "-fx-border-radius: 6px; " +
                "-fx-background-radius: 4px; " +
                "-fx-padding: 10px 15px; " +
                "-fx-font-size: 13px; " +
                "-fx-font-weight: bold; " +
                "-fx-text-fill: " + textColor + "; " +
                "-fx-alignment: center; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 2, 0, 0, 1);"
            );
        });
    }
    
    private void synchronizeScrolling(ScrollPane leftPane, ScrollPane rightPane) {
        // Synchronize vertical scrolling
        leftPane.vvalueProperty().addListener((obs, oldVal, newVal) -> {
            if (!rightPane.vvalueProperty().isBound()) {
                rightPane.setVvalue(newVal.doubleValue());
            }
        });
        
        rightPane.vvalueProperty().addListener((obs, oldVal, newVal) -> {
            if (!leftPane.vvalueProperty().isBound()) {
                leftPane.setVvalue(newVal.doubleValue());
            }
        });
        
        // Synchronize horizontal scrolling
        leftPane.hvalueProperty().addListener((obs, oldVal, newVal) -> {
            if (!rightPane.hvalueProperty().isBound()) {
                rightPane.setHvalue(newVal.doubleValue());
            }
        });
        
        rightPane.hvalueProperty().addListener((obs, oldVal, newVal) -> {
            if (!leftPane.hvalueProperty().isBound()) {
                leftPane.setHvalue(newVal.doubleValue());
            }
        });
    }
    
    /**
     * Get diff symbol based on type and side
     */
    private String getDiffSymbol(DiffAlgorithm.DiffType type, boolean isLeftSide) {
        switch (type) {
            case ADDED:
                return isLeftSide ? " " : "+";  // Show + only on right side for additions
            case REMOVED:
                return isLeftSide ? "-" : " ";  // Show - only on left side for removals
            case MODIFIED:
                return "~";  // Show ~ on both sides for modifications
            case UNCHANGED:
            default:
                return " ";  // No symbol for unchanged lines
        }
    }
    
    /**
     * Get color for diff symbols
     */
    private String getDiffSymbolColor(DiffAlgorithm.DiffType type) {
        switch (type) {
            case ADDED:
                return "#28a745";  // Green
            case REMOVED:
                return "#dc3545";  // Red
            case MODIFIED:
                return "#ffc107";  // Yellow/Orange
            case UNCHANGED:
            default:
                return "#666666";  // Gray
        }
    }
}
