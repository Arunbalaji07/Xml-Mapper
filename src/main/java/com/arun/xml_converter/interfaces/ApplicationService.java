package com.arun.xml_converter.interfaces;

import com.arun.xml_converter.model.XmlProcessingResult;

/**
 * Interface for application-level services
 * Follows Dependency Inversion Principle by providing high-level abstractions
 */
public interface ApplicationService {

    /**
     * Process XML conversion workflow
     *
     * @param rawXml  The raw XML input
     * @param soapXml The SOAP XML template
     * @return Processing result with converted XML and statistics
     * @throws Exception if processing fails
     */
    XmlProcessingResult processXmlConversion(String rawXml, String soapXml) throws Exception;

    /**
     * Validate XML content for processing
     *
     * @param xmlContent The XML content to validate
     * @param xmlType    The type of XML (for error messages)
     * @return true if valid for processing
     */
    boolean validateXmlForProcessing(String xmlContent, String xmlType);

    /**
     * Initialize the application service
     */
    void initialize();

    /**
     * Shutdown the application service and clean up resources
     */
    void shutdown();
}
