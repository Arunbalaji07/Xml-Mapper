package com.arun.xml_converter.interfaces;

import org.fxmisc.richtext.CodeArea;

import java.util.List;

/**
 * Interface for rendering diff results to UI components
 * Follows Single Responsibility Principle - handles only visual rendering
 */
public interface DiffRenderer {
    
    /**
     * Apply diff content and styling to code areas
     * @param diffLines The computed diff lines
     * @param leftCodeArea Left side code area
     * @param rightCodeArea Right side code area
     */
    void applyDiffToCodeAreas(List<DiffAlgorithm.DiffLine> diffLines, 
                             CodeArea leftCodeArea, CodeArea rightCodeArea);
    
    /**
     * Apply visual styling (background colors) to diff lines
     * @param diffLines The computed diff lines
     * @param leftCodeArea Left side code area
     * @param rightCodeArea Right side code area
     */
    void applyDiffStyling(List<DiffAlgorithm.DiffLine> diffLines, 
                         CodeArea leftCodeArea, CodeArea rightCodeArea);
    
    /**
     * Get CSS style class for a diff type
     * @param type The diff type
     * @return CSS class name
     */
    String getStyleClassForDiffType(DiffAlgorithm.DiffType type);
}
