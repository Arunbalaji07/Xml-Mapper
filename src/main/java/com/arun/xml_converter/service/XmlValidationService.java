package com.arun.xml_converter.service;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.XmlValidator;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * Service for XML validation operations
 * Implements Single Responsibility Principle by focusing only on validation
 */
@Service
public class XmlValidationService implements XmlValidator {
    
    private static final Logger logger = LoggingConfig.getLogger(XmlValidationService.class);
    
    @Override
    public boolean isValidXml(String xmlContent) {
        logger.debug("Validating XML content of length: {}", xmlContent != null ? xmlContent.length() : 0);
        
        ValidationResult result = validateXmlWithDetails(xmlContent);
        
        logger.debug("XML validation result: {}", result.isValid());
        return result.isValid();
    }
    
    @Override
    public ValidationResult validateXmlWithDetails(String xmlContent) {
        if (xmlContent == null || xmlContent.trim().isEmpty()) {
            logger.warn("XML content is null or empty");
            return new ValidationResult(false, "XML content is empty", -1, -1);
        }
        
        String cleanedContent = cleanXmlContent(xmlContent.trim());
        
        // Check if it's just placeholder text
        if (isPlaceholderText(cleanedContent)) {
            logger.debug("XML content is placeholder text");
            return new ValidationResult(false, "Placeholder text is not valid XML", -1, -1);
        }
        
        if (cleanedContent.isEmpty()) {
            logger.warn("No valid XML content found after cleaning");
            return new ValidationResult(false, "No valid XML content found", -1, -1);
        }
        
        try {
            // Use DOM4J to validate XML syntax
            org.dom4j.DocumentHelper.parseText(cleanedContent);
            logger.debug("XML validation successful");
            return new ValidationResult(true, null, -1, -1);
        } catch (Exception e) {
            logger.warn("XML validation failed: {}", e.getMessage());
            return new ValidationResult(false, e.getMessage(), -1, -1);
        }
    }
    
    @Override
    public String cleanXmlContent(String xmlContent) {
        if (xmlContent == null || xmlContent.trim().isEmpty()) {
            return "";
        }
        
        logger.debug("Cleaning XML content of length: {}", xmlContent.length());
        
        // Remove placeholder comments
        String cleaned = xmlContent.replaceAll("<!--\\s*Enter your.*?-->", "").trim();
        
        // Find the first XML declaration or root element
        String[] lines = cleaned.split("\n");
        StringBuilder cleanedText = new StringBuilder();
        boolean foundXmlContent = false;
        
        for (String line : lines) {
            String trimmedLine = line.trim();
            
            // Skip empty lines and comments before XML content
            if (!foundXmlContent && (trimmedLine.isEmpty() || 
                (trimmedLine.startsWith("<!--") && trimmedLine.endsWith("-->")))) {
                continue;
            }
            
            // Found XML declaration or root element
            if (trimmedLine.startsWith("<?xml") || trimmedLine.startsWith("<")) {
                foundXmlContent = true;
            }
            
            if (foundXmlContent) {
                cleanedText.append(line).append("\n");
            }
        }
        
        String result = cleanedText.toString().trim();
        logger.debug("Cleaned XML content length: {}", result.length());
        return result;
    }
    
    /**
     * Check if the content is placeholder text
     */
    private boolean isPlaceholderText(String content) {
        return content.equals("<!-- Enter your raw XML here -->") || 
               content.equals("<!-- Enter your SOAP XML template here -->");
    }
}
