package com.arun.xml_converter.service;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.ApplicationService;
import com.arun.xml_converter.interfaces.XmlProcessor;
import com.arun.xml_converter.interfaces.XmlValidator;
import com.arun.xml_converter.model.XmlProcessingResult;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Application-level service implementation
 * Coordinates between different services following SOLID principles
 */
@Service
public class ApplicationServiceImpl implements ApplicationService {
    
    private static final Logger logger = LoggingConfig.getLogger(ApplicationServiceImpl.class);
    
    @Autowired
    private XmlProcessor xmlProcessor;
    
    @Autowired
    private XmlValidator xmlValidator;
    
    private boolean initialized = false;

    @Override
    public XmlProcessingResult processXmlConversion(String rawXml, String soapXml) throws Exception {
        logger.info("Starting XML conversion process");
        
        if (!initialized) {
            throw new IllegalStateException("Application service not initialized");
        }
        
        // Validate inputs
        if (!validateXmlForProcessing(rawXml, "Raw XML")) {
            throw new IllegalArgumentException("Invalid Raw XML content");
        }
        
        if (!validateXmlForProcessing(soapXml, "SOAP XML")) {
            throw new IllegalArgumentException("Invalid SOAP XML content");
        }
        
        try {
            XmlProcessingResult result = xmlProcessor.processXmlMapping(rawXml, soapXml);
            logger.info("XML conversion completed successfully");
            return result;
        } catch (Exception e) {
            logger.error("XML conversion failed", e);
            throw new Exception("XML conversion failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean validateXmlForProcessing(String xmlContent, String xmlType) {
        logger.debug("Validating {} for processing", xmlType);
        
        if (xmlContent == null || xmlContent.trim().isEmpty()) {
            logger.warn("{} content is null or empty", xmlType);
            return false;
        }
        
        // Check if content is just placeholder
        String trimmed = xmlContent.trim();
        if (trimmed.equals("<!-- Enter your raw XML here -->") || 
            trimmed.equals("<!-- Enter your SOAP XML template here -->")) {
            logger.warn("{} content is placeholder text", xmlType);
            return false;
        }
        
        XmlValidator.ValidationResult result = xmlValidator.validateXmlWithDetails(xmlContent);
        if (!result.isValid()) {
            logger.warn("{} validation failed: {}", xmlType, result.errorMessage());
            return false;
        }
        
        logger.debug("{} validation successful", xmlType);
        return true;
    }

    @Override
    public void initialize() {
        logger.info("Initializing Application Service");
        
        if (xmlProcessor == null) {
            throw new IllegalStateException("XmlProcessor not injected");
        }
        
        if (xmlValidator == null) {
            throw new IllegalStateException("XmlValidator not injected");
        }
        
        initialized = true;
        logger.info("Application Service initialized successfully");
    }

    @Override
    public void shutdown() {
        logger.info("Shutting down Application Service");
        initialized = false;
        logger.info("Application Service shutdown completed");
    }
    
    /**
     * Check if the service is initialized
     */
    public boolean isInitialized() {
        return initialized;
    }
}
