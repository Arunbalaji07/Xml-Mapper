package com.arun.xml_converter.interfaces;

import javafx.stage.Stage;

/**
 * Interface for diff/comparison functionality between XML files
 * Follows Single Responsibility Principle - handles only diff-related operations
 */
public interface DiffService {
    
    /**
     * Show diff dialog comparing two XML contents
     * @param primaryStage The primary stage for dialog positioning
     * @param leftTitle Title for left panel (e.g., "Original SOAP XML")
     * @param leftContent Content for left panel
     * @param rightTitle Title for right panel (e.g., "Processed Result XML")
     * @param rightContent Content for right panel
     */
    void showDiffDialog(Stage primaryStage, String leftTitle, String leftContent, 
                       String rightTitle, String rightContent);
    
    /**
     * Generate diff statistics between two XML contents
     * @param leftContent Original content
     * @param rightContent Modified content
     * @return DiffStats object containing comparison statistics
     */
    DiffStats generateDiffStats(String leftContent, String rightContent);
    
    /**
     * Close the diff dialog if open
     */
    void closeDiffDialog();
    
    /**
     * Data class for diff statistics
     */
    class DiffStats {
        private final int totalLines;
        private final int addedLines;
        private final int removedLines;
        private final int modifiedLines;
        private final int unchangedLines;
        
        public DiffStats(int totalLines, int addedLines, int removedLines, int modifiedLines, int unchangedLines) {
            this.totalLines = totalLines;
            this.addedLines = addedLines;
            this.removedLines = removedLines;
            this.modifiedLines = modifiedLines;
            this.unchangedLines = unchangedLines;
        }
        
        public int getTotalLines() { return totalLines; }
        public int getAddedLines() { return addedLines; }
        public int getRemovedLines() { return removedLines; }
        public int getModifiedLines() { return modifiedLines; }
        public int getUnchangedLines() { return unchangedLines; }
        
        public double getChangePercentage() {
            return totalLines > 0 ? (double)(addedLines + removedLines + modifiedLines) / totalLines * 100 : 0;
        }
    }
}
