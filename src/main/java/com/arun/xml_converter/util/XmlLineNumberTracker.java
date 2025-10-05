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
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class to track line numbers for XML elements
 * Maps XML elements to their line numbers in the original text
 */
public class XmlLineNumberTracker {
    
    private static final Logger logger = LoggingConfig.getLogger(XmlLineNumberTracker.class);
    
    private final Map<String, Integer> tagLineNumbers = new HashMap<>();
    private final Map<String, java.util.List<TagOccurrence>> tagOccurrences = new HashMap<>();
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
                String line = lines[i];
                int lineNumber = i + 1; // 1-based line numbering
                
                // Look for opening tags
                if (line.contains("<") && !line.trim().startsWith("<!--") && !line.trim().startsWith("<?")) {
                    extractTagsFromLine(line, lineNumber);
                }
            }
            
            logger.debug("Built line number map with {} entries", tagLineNumbers.size());
            logger.debug("Built tag occurrences map with {} unique tags", tagOccurrences.size());
            
        } catch (Exception e) {
            logger.error("Failed to build line number map", e);
        }
    }
    
    /**
     * Extract tag names from a line and map them to line numbers
     */
    private void extractTagsFromLine(String line, int lineNumber) {
        // Look for opening tags - both self-closing and regular
        Pattern openingTagPattern = Pattern.compile("<([^/!?][^>\\s]*)(?:\\s[^>]*)?/?>");
        Matcher matcher = openingTagPattern.matcher(line);
        
        while (matcher.find()) {
            String tagName = matcher.group(1);
            
            if (tagName != null && !tagName.trim().isEmpty()) {
                // Remove namespace prefix if present
                if (tagName.contains(":")) {
                    tagName = tagName.substring(tagName.lastIndexOf(":") + 1);
                }
                
                // Try to extract value for this tag
                String value = extractValueForTag(line, tagName);
                
                // Store in simple map (for backward compatibility)
                tagLineNumbers.put(tagName.toLowerCase(), lineNumber);
                
                // Store in detailed occurrences map
                tagOccurrences.computeIfAbsent(tagName.toLowerCase(), k -> new ArrayList<>())
                    .add(new TagOccurrence(tagName, value, lineNumber));
                
                logger.debug("Mapped tag '{}' with value '{}' to line {}", tagName, value, lineNumber);
            }
        }
    }
    
    /**
     * Extract value for a specific tag from a line
     */
    private String extractValueForTag(String line, String tagName) {
        // Look for pattern: <tagName>value</tagName>
        Pattern valuePattern = Pattern.compile("<" + Pattern.quote(tagName) + "(?:\\s[^>]*)?>([^<]*)</" + Pattern.quote(tagName) + ">");
        Matcher matcher = valuePattern.matcher(line);
        
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        
        return ""; // No value found or self-closing tag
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
        if (tagName == null || tagName.trim().isEmpty()) {
            return -1;
        }
        
        String normalizedTagName = tagName.toLowerCase();
        List<TagOccurrence> occurrences = tagOccurrences.get(normalizedTagName);
        
        if (occurrences == null || occurrences.isEmpty()) {
            return getLineNumber(tagName);
        }
        
        // If we have a specific value to match (and it's not null/empty)
        if (value != null && !value.trim().isEmpty() && !"null".equals(value)) {
            for (TagOccurrence occurrence : occurrences) {
                if (value.equals(occurrence.value)) {
                    logger.debug("Found exact match for tag '{}' with value '{}' at line {}", 
                               tagName, value, occurrence.lineNumber);
                    return occurrence.lineNumber;
                }
            }
        }
        
        // For null/empty values, try to find empty tags first
        if (value == null || value.trim().isEmpty() || "null".equals(value)) {
            for (TagOccurrence occurrence : occurrences) {
                if (occurrence.value == null || occurrence.value.trim().isEmpty()) {
                    if (!occurrence.used) {
                        occurrence.used = true;
                        logger.debug("Found empty tag match for '{}' at line {}", tagName, occurrence.lineNumber);
                        return occurrence.lineNumber;
                    }
                }
            }
        }
        
        // If no exact value match or no value specified, return the first occurrence
        // But try to find unused occurrences first
        for (TagOccurrence occurrence : occurrences) {
            if (!occurrence.used) {
                occurrence.used = true; // Mark as used
                logger.debug("Found unused occurrence for tag '{}' at line {}", tagName, occurrence.lineNumber);
                return occurrence.lineNumber;
            }
        }
        
        // All occurrences used, return the first one
        logger.debug("All occurrences used, returning first for tag '{}' at line {}", 
                   tagName, occurrences.get(0).lineNumber);
        return occurrences.get(0).lineNumber;
    }
    
    /**
     * Helper class to track individual tag occurrences
     */
    private static class TagOccurrence {
        final String tagName;
        final String value;
        final int lineNumber;
        boolean used = false;
        
        TagOccurrence(String tagName, String value, int lineNumber) {
            this.tagName = tagName;
            this.value = value;
            this.lineNumber = lineNumber;
        }
        
        @Override
        public String toString() {
            return String.format("TagOccurrence{tagName='%s', value='%s', lineNumber=%d, used=%s}", 
                               tagName, value, lineNumber, used);
        }
    }
}
