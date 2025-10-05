package com.arun.xml_converter.service;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.DiffAlgorithm;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * XML-aware diff algorithm implementation
 * Focuses solely on computing differences between XML content
 */
@Component
public class XmlDiffAlgorithm implements DiffAlgorithm {
    
    private static final Logger logger = LoggingConfig.getLogger(XmlDiffAlgorithm.class);
    
    @Override
    public List<DiffLine> generateDiff(String[] leftLines, String[] rightLines) {
        logger.debug("Generating XML diff for {} left lines and {} right lines", 
                    leftLines.length, rightLines.length);
        
        List<DiffLine> result = new ArrayList<>();
        
        int leftIndex = 0;
        int rightIndex = 0;
        
        while (leftIndex < leftLines.length || rightIndex < rightLines.length) {
            if (leftIndex >= leftLines.length) {
                // Remaining right lines are additions
                result.add(new DiffLine(DiffType.ADDED, null, rightLines[rightIndex], rightIndex));
                rightIndex++;
            } else if (rightIndex >= rightLines.length) {
                // Remaining left lines are removals
                result.add(new DiffLine(DiffType.REMOVED, leftLines[leftIndex], null, leftIndex));
                leftIndex++;
            } else {
                String leftLine = leftLines[leftIndex];
                String rightLine = rightLines[rightIndex];
                
                if (leftLine.trim().equals(rightLine.trim())) {
                    // Exact match
                    result.add(new DiffLine(DiffType.UNCHANGED, leftLine, rightLine, leftIndex));
                    leftIndex++;
                    rightIndex++;
                } else if (isXmlTagFormatChange(leftLine.trim(), rightLine.trim())) {
                    // Same XML tag, different format (e.g., <tag></tag> vs <tag/>)
                    result.add(new DiffLine(DiffType.MODIFIED, leftLine, rightLine, leftIndex));
                    leftIndex++;
                    rightIndex++;
                } else if (isXmlContentChange(leftLine.trim(), rightLine.trim())) {
                    // Same XML tag, different content (e.g., <tag></tag> vs <tag>value</tag>)
                    result.add(new DiffLine(DiffType.MODIFIED, leftLine, rightLine, leftIndex));
                    leftIndex++;
                    rightIndex++;
                } else {
                    // Look ahead to see if this line appears later
                    int foundInRight = findLineInArray(leftLine.trim(), rightLines, rightIndex + 1);
                    int foundInLeft = findLineInArray(rightLine.trim(), leftLines, leftIndex + 1);
                    
                    if (foundInRight != -1 && (foundInLeft == -1 || foundInRight < foundInLeft)) {
                        // Left line found later in right - mark intermediate right lines as added
                        result.add(new DiffLine(DiffType.ADDED, null, rightLine, rightIndex));
                        rightIndex++;
                    } else if (foundInLeft != -1) {
                        // Right line found later in left - mark this left line as removed
                        result.add(new DiffLine(DiffType.REMOVED, leftLine, null, leftIndex));
                        leftIndex++;
                    } else {
                        // Neither found - treat as modification
                        result.add(new DiffLine(DiffType.MODIFIED, leftLine, rightLine, leftIndex));
                        leftIndex++;
                        rightIndex++;
                    }
                }
            }
        }
        
        logger.debug("Generated {} diff lines", result.size());
        return result;
    }
    
    private int findLineInArray(String line, String[] array, int startIndex) {
        for (int i = startIndex; i < array.length; i++) {
            if (array[i].trim().equals(line)) {
                return i;
            }
        }
        return -1;
    }
    
    /**
     * Check if two lines represent XML tag format changes (e.g., <tag></tag> vs <tag/>)
     */
    private boolean isXmlTagFormatChange(String leftLine, String rightLine) {
        String leftTag = extractSimpleTagName(leftLine);
        String rightTag = extractSimpleTagName(rightLine);
        
        if (leftTag != null && rightTag != null && leftTag.equals(rightTag)) {
            // Same tag name - check if both are empty tags in different formats
            String leftNorm = normalizeSimpleXml(leftLine);
            String rightNorm = normalizeSimpleXml(rightLine);
            return leftNorm.equals(rightNorm) && isEmptyXmlTag(leftNorm);
        }
        
        return false;
    }
    
    /**
     * Check if two lines represent XML content changes (same tag, different content)
     */
    private boolean isXmlContentChange(String leftLine, String rightLine) {
        String leftTag = extractSimpleTagName(leftLine);
        String rightTag = extractSimpleTagName(rightLine);
        
        if (leftTag != null && rightTag != null && leftTag.equals(rightTag)) {
            // Same tag name - check if content is different
            String leftContent = extractXmlContent(leftLine);
            String rightContent = extractXmlContent(rightLine);
            return !leftContent.equals(rightContent);
        }
        
        return false;
    }
    
    /**
     * Check if XML tag is empty (self-closing or empty content)
     */
    private boolean isEmptyXmlTag(String line) {
        return line.contains("/>") || line.matches(".*<[^>]+>\\s*</[^>]+>.*");
    }
    
    /**
     * Extract content from XML tag
     */
    private String extractXmlContent(String line) {
        String trimmed = line.trim();
        if (trimmed.contains("/>")) {
            return ""; // Self-closing tag has no content
        }
        
        // Extract content between > and <
        int startContent = trimmed.indexOf('>');
        int endContent = trimmed.lastIndexOf('<');
        
        if (startContent != -1 && endContent != -1 && startContent < endContent) {
            return trimmed.substring(startContent + 1, endContent).trim();
        }
        
        return "";
    }
    
    /**
     * Extract tag name simply - handles most common cases
     */
    private String extractSimpleTagName(String line) {
        String trimmed = line.trim();
        
        if (trimmed.startsWith("<") && trimmed.contains(">")) {
            // Get everything between < and first space or >
            int start = 1;
            int end = trimmed.indexOf(' ');
            if (end == -1) end = trimmed.indexOf('>');
            if (end == -1) end = trimmed.indexOf('/');
            
            if (end > start) {
                String tagName = trimmed.substring(start, end);
                return tagName.replace("/", "");
            }
        }
        
        return null;
    }
    
    /**
     * Normalize XML for comparison - convert empty tags to self-closing
     */
    private String normalizeSimpleXml(String line) {
        String normalized = line.trim();
        
        // Convert <tag></tag> to <tag/>
        normalized = normalized.replaceAll("<([^>\\s/]+)>\\s*</\\1>", "<$1/>");
        
        // Normalize self-closing: <tag /> to <tag/>
        normalized = normalized.replaceAll("<([^>]+)\\s*/>", "<$1/>");
        
        return normalized;
    }
}
