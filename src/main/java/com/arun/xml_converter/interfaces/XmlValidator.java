package com.arun.xml_converter.interfaces;

/**
 * Interface for XML validation operations
 * Follows Single Responsibility Principle by focusing only on validation
 */
public interface XmlValidator {

    /**
     * Validate if the given XML content is well-formed
     *
     * @param xmlContent The XML content to validate
     * @return true if valid XML, false otherwise
     */
    boolean isValidXml(String xmlContent);

    /**
     * Validate XML content and return detailed error information
     *
     * @param xmlContent The XML content to validate
     * @return ValidationResult containing validation status and error details
     */
    ValidationResult validateXmlWithDetails(String xmlContent);

    /**
     * Clean XML content by removing placeholder comments and invalid content
     *
     * @param xmlContent The XML content to clean
     * @return Cleaned XML content
     */
    String cleanXmlContent(String xmlContent);

    /**
     * Result of XML validation operation
     */
    record ValidationResult(boolean isValid, String errorMessage, int errorLine, int errorColumn) {
    }
}
