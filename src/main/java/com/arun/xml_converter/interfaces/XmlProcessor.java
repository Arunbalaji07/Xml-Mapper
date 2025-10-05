package com.arun.xml_converter.interfaces;

import com.arun.xml_converter.model.XmlProcessingResult;

/**
 * Interface for XML processing operations
 * Follows Single Responsibility Principle by focusing on XML processing logic
 */
public interface XmlProcessor {

    /**
     * Process XML mapping from raw XML to SOAP XML
     *
     * @param rawXml  The raw XML content
     * @param soapXml The SOAP XML template
     * @return XmlProcessingResult containing processed XML and unmapped tags
     * @throws Exception if processing fails
     */
    XmlProcessingResult processXmlMapping(String rawXml, String soapXml) throws Exception;

    /**
     * Replace values in SOAP XML with values from raw XML
     *
     * @param soapXml The SOAP XML template
     * @param rawXml  The raw XML content
     * @return ProcessResult containing final XML and unmapped tags
     * @throws Exception if processing fails
     */
    ProcessResult replaceSoapXmlValues(String soapXml, String rawXml) throws Exception;

    /**
     * Result of XML processing operation
     */
    record ProcessResult(String finalXml, java.util.List<com.arun.xml_converter.model.XmlTag> unmappedSoapTags,
                         java.util.List<com.arun.xml_converter.model.XmlTag> unmappedRawTags) {
    }
}
