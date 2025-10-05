package com.arun.xml_converter.interfaces;

/**
 * Interface for XML formatting operations
 * Follows Single Responsibility Principle by focusing only on formatting
 */
public interface XmlFormatter {

    /**
     * Format XML content with proper indentation
     *
     * @param xmlContent The XML content to format
     * @return Formatted XML content
     * @throws Exception if formatting fails
     */
    String formatXml(String xmlContent) throws Exception;

    /**
     * Format XML content with compact output (no blank lines)
     *
     * @param xmlContent The XML content to format
     * @return Compactly formatted XML content
     * @throws Exception if formatting fails
     */
    String formatXmlCompact(String xmlContent) throws Exception;

    /**
     * Format XML content in the editor
     */
    void formatXmlInEditor();
}
