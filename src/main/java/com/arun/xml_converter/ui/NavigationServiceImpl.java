package com.arun.xml_converter.ui;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.CodeEditor;
import com.arun.xml_converter.interfaces.NavigationService;
import com.arun.xml_converter.model.XmlTag;
import com.arun.xml_converter.util.XmlLineNumberTracker;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for navigation within XML editors
 * Implements NavigationProvider interface following Dependency Inversion Principle
 * Focuses on navigation logic following Single Responsibility Principle
 */
@Service
public class NavigationServiceImpl implements NavigationService {
    
    private static final Logger logger = LoggingConfig.getLogger(NavigationServiceImpl.class);
    
    @Override
    public void navigateToTagInEditor(XmlTag tag, CodeEditor editor, String editorName) {
        try {
            logger.debug("Navigating to tag '{}' with value '{}' at line {} in {} editor", 
                        tag.getTagName(), tag.getValue(), tag.getLineNumber(), editorName);
            
            // If we have a line number from the tag, use it directly for more accuracy
            if (tag.getLineNumber() > 0) {
                boolean success = navigateToLine(tag.getLineNumber(), editor, editorName);
                if (success) {
                    logger.debug("Successfully navigated to line {} for tag '{}'", 
                               tag.getLineNumber(), tag.getTagName());
                    return;
                }
            }
            
            // Fallback: try to find the tag by content matching
            String content = editor.getTextContent();
            String tagName = tag.getTagName();
            String tagValue = tag.getValue();
            
            // Find the exact tag position using value-based matching
            int tagPosition = findExactTagPosition(content, tagName, tagValue);
            
            if (tagPosition >= 0) {
                // Find the tag name boundaries for selection
                int tagEnd = content.indexOf('>', tagPosition);
                if (tagEnd > tagPosition) {
                    int tagNameStart = tagPosition + 1; // Skip '<'
                    int tagNameEnd = Math.min(tagEnd, tagNameStart + tagName.length());
                    
                    // Navigate and select the tag name
                    editor.navigateToPositionAndSelect(tagNameStart, tagNameEnd);
                } else {
                    // Fallback: just navigate to position
                    editor.navigateToPosition(tagPosition);
                }
                
                logger.debug("Successfully navigated to tag '{}' with value '{}' at position {}", 
                           tagName, tagValue, tagPosition);
            } else {
                logger.warn("Could not find tag '{}' with value '{}' in {}", tagName, tagValue, editorName);
            }
        } catch (Exception e) {
            logger.error("Error navigating to tag '{}' in {}", tag.getTagName(), editorName, e);
        }
    }
    
    /**
     * Find the exact position of a tag with specific value in XML content
     */
    private int findExactTagPosition(String content, String tagName, String expectedValue) {
        logger.debug("Searching for tag '{}' with value '{}'", tagName, expectedValue);
        
        if (content == null || tagName == null) {
            return -1;
        }
        
        // If we have a specific value to match (and it's not null/empty), find the exact tag
        if (expectedValue != null && !expectedValue.trim().isEmpty() && !"null".equals(expectedValue)) {
            return findTagWithValue(content, tagName, expectedValue);
        }
        
        // For null/empty values or SOAP XML tags, find empty tags or first occurrence
        if (expectedValue == null || expectedValue.trim().isEmpty() || "null".equals(expectedValue)) {
            return findEmptyTagOccurrence(content, tagName);
        }
        
        // Fallback: find first occurrence
        return findFirstTagOccurrence(content, tagName);
    }
    
    /**
     * Find a tag with a specific value
     */
    private int findTagWithValue(String content, String tagName, String value) {
        // Pattern to match: <tagName>value</tagName> or <tagName ...>value</tagName>
        String pattern = "<" + Pattern.quote(tagName) + "(?:\\s[^>]*)?>\\s*" + Pattern.quote(value) + "\\s*</" + Pattern.quote(tagName) + ">";
        Pattern regex = Pattern.compile(pattern);
        Matcher matcher = regex.matcher(content);
        
        if (matcher.find()) {
            logger.debug("Found tag '{}' with value '{}' at position {}", tagName, value, matcher.start());
            return matcher.start();
        }
        
        // Fallback: try to find tag and value separately but close to each other
        return findTagNearValue(content, tagName, value);
    }
    
    /**
     * Find a tag that appears near a specific value
     */
    private int findTagNearValue(String content, String tagName, String value) {
        String[] lines = content.split("\r?\n");
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            
            // Check if this line contains both the tag and the value
            if (line.contains("<" + tagName) && line.contains(value)) {
                int tagStart = line.indexOf("<" + tagName);
                if (tagStart >= 0) {
                    // Calculate absolute position in content
                    int lineStartPos = 0;
                    for (int j = 0; j < i; j++) {
                        lineStartPos += lines[j].length() + 1; // +1 for newline
                    }
                    return lineStartPos + tagStart;
                }
            }
        }
        
        return findFirstTagOccurrence(content, tagName);
    }
    
    /**
     * Find empty tag occurrence (for SOAP XML with null/empty values)
     */
    private int findEmptyTagOccurrence(String content, String tagName) {
        logger.debug("Searching for empty tag '{}'", tagName);
        
        // Look for empty tags: <tagName></tagName> or <tagName/>
        String[] emptyPatterns = {
            "<" + tagName + "></" + tagName + ">",  // <tag></tag>
            "<" + tagName + " ></" + tagName + ">", // <tag ></tag>
            "<" + tagName + "/>",                   // <tag/>
            "<" + tagName + " />",                  // <tag />
            "<" + tagName + ">\\s*</" + tagName + ">" // <tag> </tag> (with whitespace)
        };
        
        for (String pattern : emptyPatterns) {
            Pattern regex = Pattern.compile(pattern);
            Matcher matcher = regex.matcher(content);
            if (matcher.find()) {
                logger.debug("Found empty tag '{}' at position {}", tagName, matcher.start());
                return matcher.start();
            }
        }
        
        // Fallback to first occurrence if no empty pattern found
        return findFirstTagOccurrence(content, tagName);
    }
    
    /**
     * Find the first occurrence of a tag
     */
    private int findFirstTagOccurrence(String content, String tagName) {
        String[] searchPatterns = {
            "<" + tagName + ">", 
            "<" + tagName + " ", 
            "<" + tagName + "/>",
            "<" + tagName + "\t",
            "<" + tagName + "\n"
        };
        
        for (String pattern : searchPatterns) {
            int pos = content.indexOf(pattern);
            if (pos >= 0) {
                logger.debug("Found first occurrence of tag '{}' at position {}", tagName, pos);
                return pos;
            }
        }
        
        logger.debug("No occurrence found for tag '{}'", tagName);
        return -1;
    }
    
    
    @Override
    public boolean findAndHighlightTag(String tagName, CodeEditor editor, String editorName) {
        try {
            logger.debug("Finding and highlighting tag '{}' in {} editor", tagName, editorName);
            
            String content = editor.getTextContent();
            int tagPosition = findFirstTagOccurrence(content, tagName);
            
            if (tagPosition >= 0) {
                int tagEnd = content.indexOf('>', tagPosition);
                if (tagEnd > tagPosition) {
                    int tagNameStart = tagPosition + 1; // Skip '<'
                    int tagNameEnd = Math.min(tagEnd, tagNameStart + tagName.length());
                    
                    editor.navigateToPositionAndSelect(tagNameStart, tagNameEnd);
                    logger.debug("Successfully highlighted tag '{}' at position {}", tagName, tagPosition);
                    return true;
                } else {
                    editor.navigateToPosition(tagPosition);
                    return true;
                }
            }
            
            logger.warn("Could not find tag '{}' in {}", tagName, editorName);
            return false;
        } catch (Exception e) {
            logger.error("Error finding and highlighting tag '{}' in {}", tagName, editorName, e);
            return false;
        }
    }

    @Override
    public boolean navigateToLine(int lineNumber, CodeEditor editor, String editorName) {
        try {
            logger.debug("Navigating to line {} in {} editor", lineNumber, editorName);
            
            if (lineNumber <= 0) {
                logger.warn("Invalid line number: {}", lineNumber);
                return false;
            }
            
            String content = editor.getTextContent();
            String[] lines = content.split("\r?\n");
            
            if (lineNumber > lines.length) {
                logger.warn("Line number {} exceeds total lines {} in {}", lineNumber, lines.length, editorName);
                return false;
            }
            
            // Calculate position of the line
            int position = 0;
            for (int i = 0; i < lineNumber - 1; i++) {
                position += lines[i].length() + 1; // +1 for newline character
            }
            
            editor.navigateToPosition(position);
            logger.debug("Successfully navigated to line {} at position {} in {}", lineNumber, position, editorName);
            return true;
            
        } catch (Exception e) {
            logger.error("Error navigating to line {} in {}", lineNumber, editorName, e);
            return false;
        }
    }

    @Override
    public boolean searchAndNavigate(String searchText, CodeEditor editor, String editorName) {
        try {
            logger.debug("Searching for text '{}' in {} editor", searchText, editorName);
            
            if (searchText == null || searchText.trim().isEmpty()) {
                logger.warn("Search text is null or empty");
                return false;
            }
            
            String content = editor.getTextContent();
            int position = content.indexOf(searchText);
            
            if (position >= 0) {
                editor.navigateToPositionAndSelect(position, position + searchText.length());
                logger.debug("Successfully found and navigated to text '{}' at position {}", searchText, position);
                return true;
            }
            
            logger.warn("Could not find text '{}' in {}", searchText, editorName);
            return false;
            
        } catch (Exception e) {
            logger.error("Error searching for text '{}' in {}", searchText, editorName, e);
            return false;
        }
    }

}
