package com.arun.xml_converter.service;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.DiffAlgorithm;
import com.arun.xml_converter.interfaces.DiffRenderer;
import org.fxmisc.richtext.CodeArea;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Implementation of DiffRenderer for applying visual styling to diff results
 * Handles content application and visual styling
 */
@Component
public class DiffRendererImpl implements DiffRenderer {
    
    private static final Logger logger = LoggingConfig.getLogger(DiffRendererImpl.class);
    
    @Override
    public void applyDiffToCodeAreas(List<DiffAlgorithm.DiffLine> diffLines, 
                                    CodeArea leftCodeArea, CodeArea rightCodeArea) {
        logger.debug("Applying diff to code areas with {} lines", diffLines.size());
        
        StringBuilder leftText = new StringBuilder();
        StringBuilder rightText = new StringBuilder();
        
        for (DiffAlgorithm.DiffLine diffLine : diffLines) {
            String leftLine = diffLine.leftLine != null ? diffLine.leftLine : "";
            String rightLine = diffLine.rightLine != null ? diffLine.rightLine : "";
            
            leftText.append(leftLine).append("\n");
            rightText.append(rightLine).append("\n");
        }
        
        // Set content
        leftCodeArea.replaceText(leftText.toString());
        rightCodeArea.replaceText(rightText.toString());
        
        // Apply styling
        applyDiffStyling(diffLines, leftCodeArea, rightCodeArea);
    }
    
    @Override
    public void applyDiffStyling(List<DiffAlgorithm.DiffLine> diffLines, 
                                CodeArea leftCodeArea, CodeArea rightCodeArea) {
        logger.debug("Applying diff styling to {} lines", diffLines.size());
        
        // Apply background colors based on diff type using CSS style classes
        for (int i = 0; i < diffLines.size(); i++) {
            DiffAlgorithm.DiffLine diffLine = diffLines.get(i);
            String styleClass = getStyleClassForDiffType(diffLine.type);
            
            // Apply to left code area
            if (diffLine.leftLine != null && i < leftCodeArea.getParagraphs().size()) {
                leftCodeArea.setParagraphStyle(i, Collections.singletonList(styleClass));
            }
            
            // Apply to right code area
            if (diffLine.rightLine != null && i < rightCodeArea.getParagraphs().size()) {
                rightCodeArea.setParagraphStyle(i, Collections.singletonList(styleClass));
            }
        }
    }
    
    @Override
    public String getStyleClassForDiffType(DiffAlgorithm.DiffType type) {
        switch (type) {
            case ADDED:
                return "diff-added";
            case REMOVED:
                return "diff-removed";
            case MODIFIED:
                return "diff-modified";
            case UNCHANGED:
            default:
                return "diff-unchanged";
        }
    }
}
