package com.arun.xml_converter.interfaces;

import javafx.scene.Node;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.fxmisc.richtext.CodeArea;

import java.util.List;
import java.util.function.IntFunction;

/**
 * Interface for creating diff UI components
 * Follows Single Responsibility Principle - handles only UI creation
 */
public interface DiffUIFactory {
    
    /**
     * Create the main header section with titles and statistics
     */
    HBox createHeader(String leftTitle, String rightTitle);
    
    /**
     * Create the diff content area with code editors
     */
    SplitPane createDiffContent();
    
    /**
     * Create the button bar with action buttons
     */
    HBox createButtonBar();
    
    /**
     * Create custom line number factory for left code area
     */
    IntFunction<Node> createLeftLineNumberFactory(List<DiffAlgorithm.DiffLine> diffLines);
    
    /**
     * Create custom line number factory for right code area
     */
    IntFunction<Node> createRightLineNumberFactory(List<DiffAlgorithm.DiffLine> diffLines);
    
    /**
     * Get the left code area
     */
    CodeArea getLeftCodeArea();
    
    /**
     * Get the right code area
     */
    CodeArea getRightCodeArea();
    
    /**
     * Update statistics display
     */
    void updateStatsDisplay(DiffService.DiffStats stats);
}
