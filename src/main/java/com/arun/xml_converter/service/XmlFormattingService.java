package com.arun.xml_converter.service;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.XmlFormatter;
import com.arun.xml_converter.interfaces.XmlValidator;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

/**
 * Service for XML formatting operations
 * Implements Single Responsibility Principle by focusing only on formatting
 */
@Service
public class XmlFormattingService implements XmlFormatter {
    
    private static final Logger logger = LoggingConfig.getLogger(XmlFormattingService.class);
    
    @Autowired
    private XmlValidator xmlValidator;
    
    @Override
    public String formatXml(String xmlContent) throws Exception {
        if (xmlContent == null || xmlContent.trim().isEmpty()) {
            logger.warn("Cannot format null or empty XML content");
            return xmlContent;
        }
        
        logger.debug("Formatting XML content of length: {}", xmlContent.length());
        
        String cleanedXml = xmlValidator.cleanXmlContent(xmlContent.trim());
        if (cleanedXml.isEmpty()) {
            logger.warn("No valid XML found for formatting, returning original content");
            return xmlContent;
        }
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            org.w3c.dom.Document document = builder.parse(new ByteArrayInputStream(cleanedXml.getBytes(StandardCharsets.UTF_8)));
            
            StringWriter writer = new StringWriter();
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.setOutputProperty(OutputKeys.METHOD, "xml");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            // Prevent extra whitespace
            transformer.setOutputProperty(OutputKeys.STANDALONE, "no");
            transformer.transform(new DOMSource(document), new StreamResult(writer));
            
            // Remove standalone attribute from XML declaration if present
            String result = writer.toString();
            result = result.replaceFirst("\\s+standalone=\"no\"", "");
            
            // For regular formatting, keep some readability (don't remove all blank lines)
            result = cleanupFormattedXmlReadable(result);
            
            logger.debug("XML formatting completed successfully");
            return result;
        } catch (Exception e) {
            logger.error("Failed to format XML: {}", e.getMessage());
            // Fallback to simple formatting
            return formatXmlSimple(xmlContent);
        }
    }
    
    @Override
    public String formatXmlCompact(String xmlContent) throws Exception {
        if (xmlContent == null || xmlContent.trim().isEmpty()) {
            logger.warn("Cannot format null or empty XML content");
            return xmlContent;
        }
        
        logger.debug("Formatting XML content compactly of length: {}", xmlContent.length());
        
        String cleanedXml = xmlValidator.cleanXmlContent(xmlContent.trim());
        if (cleanedXml.isEmpty()) {
            logger.warn("No valid XML found for compact formatting, returning original content");
            return xmlContent;
        }
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            org.w3c.dom.Document document = builder.parse(new ByteArrayInputStream(cleanedXml.getBytes(StandardCharsets.UTF_8)));
            
            StringWriter writer = new StringWriter();
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.setOutputProperty(OutputKeys.METHOD, "xml");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty(OutputKeys.STANDALONE, "no");
            transformer.transform(new DOMSource(document), new StreamResult(writer));
            
            // Remove standalone attribute from XML declaration if present
            String result = writer.toString();
            result = result.replaceFirst("\\s+standalone=\"no\"", "");
            
            // For compact formatting, remove ALL blank lines
            result = cleanupFormattedXmlCompact(result);
            
            logger.debug("Compact XML formatting completed successfully");
            return result;
        } catch (Exception e) {
            logger.error("Failed to format XML compactly: {}", e.getMessage());
            // Fallback to simple compact formatting
            return formatXmlSimpleCompact(xmlContent);
        }
    }

    @Override
    public void formatXmlInEditor() {
        // This method will be implemented in the editor component
        throw new UnsupportedOperationException("This method should be implemented by the editor component");
    }
    
    /**
     * Cleanup formatted XML for readability (keeps some spacing)
     */
    private String cleanupFormattedXmlReadable(String xml) {
        if (xml == null || xml.trim().isEmpty()) {
            return xml;
        }
        
        // Normalize line endings
        xml = xml.replaceAll("\r\n", "\n").replaceAll("\r", "\n");
        
        // Remove excessive blank lines but keep some for readability
        String[] lines = xml.split("\n");
        StringBuilder cleaned = new StringBuilder();
        boolean previousLineWasEmpty = false;
        
        for (String line : lines) {
            String trimmedLine = line.trim();
            boolean currentLineIsEmpty = trimmedLine.isEmpty();
            
            // Skip consecutive empty lines (keep only one for readability)
            if (currentLineIsEmpty && previousLineWasEmpty) {
                continue;
            }
            
            cleaned.append(line).append("\n");
            previousLineWasEmpty = currentLineIsEmpty;
        }
        
        String result = cleaned.toString();
        
        // Clean up trailing whitespace
        result = result.replaceAll("\\s+$", "");
        if (!result.isEmpty() && !result.endsWith("\n")) {
            result += "\n";
        }
        
        return result;
    }
    
    /**
     * Cleanup formatted XML for compact output (removes all blank lines)
     */
    private String cleanupFormattedXmlCompact(String xml) {
        if (xml == null || xml.trim().isEmpty()) {
            return xml;
        }
        
        // Normalize line endings
        xml = xml.replaceAll("\r\n", "\n").replaceAll("\r", "\n");
        
        // Remove ALL blank lines for compact output
        String[] lines = xml.split("\n");
        StringBuilder cleaned = new StringBuilder();
        
        for (String line : lines) {
            String trimmedLine = line.trim();
            // Only keep lines that have actual XML content
            if (!trimmedLine.isEmpty()) {
                cleaned.append(line).append("\n");
            }
        }
        
        String result = cleaned.toString();
        
        // Clean up trailing whitespace
        result = result.replaceAll("\\s+$", "");
        if (!result.isEmpty() && !result.endsWith("\n")) {
            result += "\n";
        }
        
        return result;
    }
    
    /**
     * Comprehensive cleanup of formatted XML (legacy method)
     */
    private String cleanupFormattedXml(String xml) {
        if (xml == null || xml.trim().isEmpty()) {
            return xml;
        }
        
        // First, normalize line endings
        xml = xml.replaceAll("\r\n", "\n").replaceAll("\r", "\n");
        
        // Remove any blank lines between XML elements
        String[] lines = xml.split("\n");
        StringBuilder cleaned = new StringBuilder();
        
        for (String line : lines) {
            String trimmedLine = line.trim();
            // Only keep lines that have actual XML content
            if (!trimmedLine.isEmpty()) {
                cleaned.append(line).append("\n");
            }
        }
        
        String result = cleaned.toString();
        
        // Remove any trailing whitespace and ensure proper ending
        result = result.replaceAll("\\s+$", "");
        if (!result.isEmpty() && !result.endsWith("\n")) {
            result += "\n";
        }
        
        return result;
    }
    
    /**
     * Clean up extra blank lines from formatted XML (legacy method)
     */
    private String cleanupExtraBlankLines(String xml) {
        if (xml == null || xml.trim().isEmpty()) {
            return xml;
        }
        
        // More aggressive cleanup - remove ALL blank lines between XML elements
        String[] lines = xml.split("\r?\n");
        StringBuilder cleaned = new StringBuilder();
        
        for (String line : lines) {
            // Only keep lines that have actual content (not just whitespace)
            if (!line.trim().isEmpty()) {
                cleaned.append(line).append("\n");
            }
        }
        
        // Remove trailing newlines and ensure single newline at end
        String result = cleaned.toString().replaceAll("\n+$", "");
        if (!result.isEmpty()) {
            result += "\n";
        }
        
        return result;
    }
    
    /**
     * Simple XML formatting as fallback
     */
    private String formatXmlSimple(String xml) {
        logger.debug("Using simple XML formatting as fallback");
        
        try {
            xml = xml.replaceAll(">\\s*<", ">\n<");
            
            String[] lines = xml.split("\n");
            StringBuilder formatted = new StringBuilder();
            int indent = 0;
            
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                if (line.startsWith("</")) {
                    indent = Math.max(0, indent - 2);
                }
                
                formatted.append(" ".repeat(indent)).append(line).append("\n");
                
                if (line.startsWith("<") && !line.startsWith("</") && !line.endsWith("/>") && !line.contains("</")) {
                    indent += 2;
                }
            }
            
            // Clean up the result with readable formatting
            String result = formatted.toString().trim();
            return cleanupFormattedXmlReadable(result);
        } catch (Exception e) {
            logger.error("Simple XML formatting also failed: {}", e.getMessage());
            return xml;
        }
    }
    
    /**
     * Simple compact XML formatting as fallback
     */
    private String formatXmlSimpleCompact(String xml) {
        logger.debug("Using simple compact XML formatting as fallback");
        
        try {
            xml = xml.replaceAll(">\\s*<", ">\n<");
            
            String[] lines = xml.split("\n");
            StringBuilder formatted = new StringBuilder();
            int indent = 0;
            
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                if (line.startsWith("</")) {
                    indent = Math.max(0, indent - 2);
                }
                
                formatted.append(" ".repeat(indent)).append(line).append("\n");
                
                if (line.startsWith("<") && !line.startsWith("</") && !line.endsWith("/>") && !line.contains("</")) {
                    indent += 2;
                }
            }
            
            // Clean up the result with compact formatting (no blank lines)
            String result = formatted.toString().trim();
            return cleanupFormattedXmlCompact(result);
        } catch (Exception e) {
            logger.error("Simple compact XML formatting also failed: {}", e.getMessage());
            return xml;
        }
    }
}
