package com.arun.xml_converter.interfaces;

import java.util.List;

/**
 * Interface for diff algorithm implementations
 * Follows Single Responsibility Principle - handles only diff computation
 */
public interface DiffAlgorithm {
    
    /**
     * Generate diff between two sets of lines
     * @param leftLines Lines from left content
     * @param rightLines Lines from right content
     * @return List of DiffLine objects representing the differences
     */
    List<DiffLine> generateDiff(String[] leftLines, String[] rightLines);
    
    /**
     * Data class representing a single line in the diff
     */
    class DiffLine {
        public final DiffType type;
        public final String leftLine;
        public final String rightLine;
        public final int lineNumber;
        
        public DiffLine(DiffType type, String leftLine, String rightLine, int lineNumber) {
            this.type = type;
            this.leftLine = leftLine;
            this.rightLine = rightLine;
            this.lineNumber = lineNumber;
        }
    }
    
    /**
     * Enum representing different types of diff changes
     */
    enum DiffType {
        UNCHANGED, MODIFIED, ADDED, REMOVED
    }
}
