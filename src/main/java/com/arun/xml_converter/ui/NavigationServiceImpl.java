package com.arun.xml_converter.ui;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.CodeEditor;
import com.arun.xml_converter.interfaces.NavigationService;
import com.arun.xml_converter.model.XmlTag;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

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
            logger.debug("Navigating to tag '{}' in {} editor", tag.getTagName(), editorName);
            
            String content = editor.getTextContent();
            String tagName = tag.getTagName();
            
            // Find the tag position with value matching
            int tagPosition = findTagPositionWithValue(content, tagName, tag.getParentPath(), tag.getValue());
            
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
                
                logger.debug("Successfully navigated to tag '{}' at position {}", tagName, tagPosition);
            } else {
                logger.warn("Could not find tag '{}' in {}", tagName, editorName);
            }
        } catch (Exception e) {
            logger.error("Error navigating to tag '{}' in {}", tag.getTagName(), editorName, e);
        }
    }
    
    /**
     * Find the position of a tag in XML content using exact path and value matching
     */
    private int findTagPositionWithValue(String content, String tagName, String parentPath, String expectedValue) {
        logger.debug("Searching for tag '{}' with parent path '{}' and value '{}'", tagName, parentPath, expectedValue);
        
        try {
            String cleanContent = cleanXmlContent(content);
            if (cleanContent == null || cleanContent.trim().isEmpty()) {
                return findTagPositionFallback(content, tagName);
            }
            
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            
            // Suppress XML parser error output
            builder.setErrorHandler(new org.xml.sax.ErrorHandler() {
                @Override
                public void warning(org.xml.sax.SAXParseException exception) {}
                @Override
                public void error(org.xml.sax.SAXParseException exception) throws org.xml.sax.SAXException {
                    throw exception;
                }
                @Override
                public void fatalError(org.xml.sax.SAXParseException exception) throws org.xml.sax.SAXException {
                    throw exception;
                }
            });
            
            ByteArrayInputStream inputStream = new ByteArrayInputStream(cleanContent.getBytes("UTF-8"));
            org.w3c.dom.Document doc = builder.parse(inputStream);
            
            List<TagPosition> matchingTags = findTagsByPathAndValue(doc.getDocumentElement(), tagName, 
                                                                   parentPath, expectedValue, "", content);
            
            if (!matchingTags.isEmpty()) {
                TagPosition match = matchingTags.get(0);
                logger.debug("Found exact match at position: {}", match.position);
                return match.position;
            }
            
        } catch (Exception e) {
            logger.debug("Error in XML parsing for navigation, using fallback: {}", e.getMessage());
        }
        
        return findTagPositionFallback(content, tagName);
    }
    
    /**
     * Recursively find tags by their exact path and value
     */
    private List<TagPosition> findTagsByPathAndValue(Element element, String targetTag, String targetPath, 
                                                    String expectedValue, String currentPath, String content) {
        List<TagPosition> matches = new ArrayList<>();
        
        String tagName = element.getLocalName() != null ? element.getLocalName() : element.getNodeName();
        String fullPath = currentPath.isEmpty() ? tagName : currentPath + " > " + tagName;
        
        boolean isTargetTag = tagName.equals(targetTag);
        boolean isCorrectPath = targetPath == null || targetPath.isEmpty() || currentPath.equals(targetPath);
        
        String elementValue = element.getTextContent() != null ? element.getTextContent().trim() : "";
        boolean isCorrectValue = expectedValue == null || expectedValue.isEmpty() || elementValue.equals(expectedValue);
        
        if (isTargetTag && isCorrectPath && isCorrectValue) {
            int position = findTagPositionInContent(content, element, fullPath);
            if (position >= 0) {
                matches.add(new TagPosition(position, fullPath, tagName));
            }
        }
        
        // Recursively search child elements
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE) {
                matches.addAll(findTagsByPathAndValue((Element) child, targetTag, targetPath, 
                                                    expectedValue, fullPath, content));
            }
        }
        
        return matches;
    }
    
    /**
     * Find the exact position of a specific element in the content string
     */
    private int findTagPositionInContent(String content, Element element, String path) {
        String tagName = element.getLocalName() != null ? element.getLocalName() : element.getNodeName();
        
        String[] patterns = {
            "<" + tagName + ">",
            "<" + tagName + " ",
            "<" + tagName + "/>",
            "<p:" + tagName + ">",
            "<p:" + tagName + " ",
            "<p:" + tagName + "/>",
            ":" + tagName + ">",
            ":" + tagName + " ",
            ":" + tagName + "/>"
        };
        
        for (String pattern : patterns) {
            int pos = content.indexOf(pattern);
            if (pos >= 0) {
                return pos;
            }
        }
        
        return -1;
    }
    
    /**
     * Clean XML content by removing placeholder comments and non-XML content
     */
    private String cleanXmlContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            return null;
        }
        
        String cleaned = content.replaceAll("<!--\\s*Enter your.*?-->", "").trim();
        
        int xmlStart = -1;
        int xmlDeclStart = cleaned.indexOf("<?xml");
        if (xmlDeclStart >= 0) {
            xmlStart = xmlDeclStart;
        } else {
            int firstTag = cleaned.indexOf('<');
            if (firstTag >= 0 && firstTag < cleaned.length() - 1) {
                char nextChar = cleaned.charAt(firstTag + 1);
                if (Character.isLetter(nextChar) || nextChar == '_' || nextChar == ':') {
                    xmlStart = firstTag;
                }
            }
        }
        
        if (xmlStart >= 0) {
            return cleaned.substring(xmlStart).trim();
        }
        
        return null;
    }
    
    /**
     * Fallback method using simple pattern matching
     */
    private int findTagPositionFallback(String content, String tagName) {
        logger.debug("Using fallback search for tag: {}", tagName);
        
        String[] searchPatterns = {
            "<" + tagName + ">", "<" + tagName + " ", "<" + tagName + "/>",
            "<p:" + tagName + ">", "<p:" + tagName + " ", "<p:" + tagName + "/>",
            ":" + tagName + ">", ":" + tagName + " ", ":" + tagName + "/>"
        };
        
        for (String pattern : searchPatterns) {
            int pos = content.indexOf(pattern);
            if (pos >= 0) {
                logger.debug("Fallback found: {} at position: {}", pattern, pos);
                return pos;
            }
        }
        
        return -1;
    }
    
    @Override
    public boolean findAndHighlightTag(String tagName, CodeEditor editor, String editorName) {
        try {
            logger.debug("Finding and highlighting tag '{}' in {} editor", tagName, editorName);
            
            String content = editor.getTextContent();
            int tagPosition = findTagPositionFallback(content, tagName);
            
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

    /**
     * Helper class to store tag position and path information
     */
    private static class TagPosition {
        int position;
        String path;
        String tagName;
        
        TagPosition(int position, String path, String tagName) {
            this.position = position;
            this.path = path;
            this.tagName = tagName;
        }
    }
}
