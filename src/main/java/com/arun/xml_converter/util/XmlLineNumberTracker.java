package com.arun.xml_converter.util;

import com.arun.xml_converter.config.LoggingConfig;
import org.slf4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class to track line numbers for XML elements
 * Maps XML elements to their line numbers in the original text
 */
public class XmlLineNumberTracker {
    
    private static final Logger logger = LoggingConfig.getLogger(XmlLineNumberTracker.class);
    
    private final Map<String, Integer> tagLineNumbers = new HashMap<>();
    private final String originalXml;
    
    public XmlLineNumberTracker(String xmlContent) {
        this.originalXml = xmlContent;
        buildLineNumberMap();
    }
    
    /**
     * Build a map of tag paths to line numbers
     */
    private void buildLineNumberMap() {
        if (originalXml == null || originalXml.trim().isEmpty()) {
            return;
        }
        
        try {
            String[] lines = originalXml.split("\r?\n");
            
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i].trim();
                int lineNumber = i + 1; // 1-based line numbering
                
                // Look for opening tags
                if (line.contains("<") && !line.startsWith("<!--") && !line.startsWith("<?")) {
                    extractTagsFromLine(line, lineNumber);
                }
            }
            
            logger.debug("Built line number map with {} entries", tagLineNumbers.size());
            
        } catch (Exception e) {
            logger.error("Failed to build line number map", e);
        }
    }
    
    /**
     * Extract tag names from a line and map them to line numbers
     */
    private void extractTagsFromLine(String line, int lineNumber) {
        // Simple regex to find opening tags
        String[] parts = line.split("<");
        
        for (String part : parts) {
            if (part.contains(">")) {
                String tagPart = part.substring(0, part.indexOf(">"));
                
                // Skip closing tags and self-closing tags processing for line mapping
                if (!tagPart.startsWith("/") && !tagPart.trim().isEmpty()) {
                    // Extract tag name (remove attributes)
                    String tagName = tagPart.split("\\s+")[0].trim();
                    
                    // Remove namespace prefix if present
                    if (tagName.contains(":")) {
                        tagName = tagName.substring(tagName.lastIndexOf(":") + 1);
                    }
                    
                    if (!tagName.isEmpty()) {
                        tagLineNumbers.put(tagName.toLowerCase(), lineNumber);
                        logger.debug("Mapped tag '{}' to line {}", tagName, lineNumber);
                    }
                }
            }
        }
    }
    
    /**
     * Get line number for a specific tag name
     */
    public int getLineNumber(String tagName) {
        if (tagName == null || tagName.trim().isEmpty()) {
            return -1;
        }
        
        // Try exact match first
        Integer lineNumber = tagLineNumbers.get(tagName.toLowerCase());
        if (lineNumber != null) {
            return lineNumber;
        }
        
        // Try without namespace prefix
        if (tagName.contains(":")) {
            String localName = tagName.substring(tagName.lastIndexOf(":") + 1);
            lineNumber = tagLineNumbers.get(localName.toLowerCase());
            if (lineNumber != null) {
                return lineNumber;
            }
        }
        
        return -1; // Not found
    }
    
    /**
     * Get line number for a tag with parent path context
     */
    public int getLineNumberWithContext(String tagName, String parentPath) {
        // First try to get basic line number
        int basicLineNumber = getLineNumber(tagName);
        
        // For now, return the basic line number
        // In a more sophisticated implementation, we could track hierarchical paths
        return basicLineNumber;
    }
    
    /**
     * Get all tracked tags and their line numbers
     */
    public Map<String, Integer> getAllTagLineNumbers() {
        return new HashMap<>(tagLineNumbers);
    }
    
    /**
     * Find line number by searching for tag in context
     */
    public int findLineNumberInContext(String tagName, String value, String parentPath) {
        if (originalXml == null) {
            return -1;
        }
        
        String[] lines = originalXml.split("\r?\n");
        
        // Look for the tag with specific value
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            
            // Check if this line contains the tag
            if (line.contains("<" + tagName) || line.contains("<" + tagName + ">") || 
                line.contains("<" + tagName + " ")) {
                
                // If we have a value, try to match it
                if (value != null && !value.trim().isEmpty()) {
                    // Look for the value in this line or nearby lines
                    if (line.contains(value) || 
                        (i + 1 < lines.length && lines[i + 1].contains(value))) {
                        return i + 1;
                    }
                } else {
                    // No value to match, return first occurrence
                    return i + 1;
                }
            }
        }
        
        // Fallback to basic line number
        return getLineNumber(tagName);
    }
}
