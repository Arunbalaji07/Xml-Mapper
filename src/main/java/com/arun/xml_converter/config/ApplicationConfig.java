package com.arun.xml_converter.config;

import com.arun.xml_converter.interfaces.*;
import com.arun.xml_converter.service.*;
import com.arun.xml_converter.ui.XmlCodeEditorImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Spring configuration for dependency injection
 * Wires all components together following Dependency Inversion Principle
 */
@Configuration
public class ApplicationConfig {
    
    /**
     * XML Validator bean
     */
    @Bean
    @Primary
    public XmlValidator xmlValidator() {
        return new XmlValidationService();
    }
    
    /**
     * XML Formatter bean
     */
    @Bean
    @Primary
    public XmlFormatter xmlFormatter() {
        XmlFormattingService service = new XmlFormattingService();
        // Note: @Autowired will handle the xmlValidator injection
        return service;
    }
    
    /**
     * XML Processor bean
     */
    @Bean
    @Primary
    public XmlProcessor xmlProcessor() {
        XmlProcessingServiceImpl service = new XmlProcessingServiceImpl();
        // Note: @Autowired will handle the xmlValidator injection
        return service;
    }
    
    /**
     * File Operations bean
     */
    @Bean
    @Primary
    public FileOperations fileOperations() {
        return new FileOperationsService();
    }
    
    /**
     * Application Service bean
     */
    @Bean
    @Primary
    public ApplicationService applicationService() {
        ApplicationServiceImpl service = new ApplicationServiceImpl();
        // Note: @Autowired will handle the dependency injections
        return service;
    }
    
    /**
     * UI Controller bean
     */
    @Bean
    @Primary
    public UIController uiController() {
        // The MainControllerImpl will be created by JavaFX and managed by Spring
        // This is just for interface binding
        return new UIControllerProxy();
    }
    
    /**
     * Code Editor factory bean
     */
    @Bean
    public CodeEditorFactory codeEditorFactory() {
        return new CodeEditorFactory();
    }
    
    /**
     * Proxy class for UI Controller to handle JavaFX integration
     */
    private static class UIControllerProxy implements UIController {
        @Override
        public void updateStatus(String message) {
            // This will be overridden by the actual MainControllerImpl
        }
        
        @Override
        public void showErrorAlert(String title, String message) {
            // This will be overridden by the actual MainControllerImpl
        }
        
        @Override
        public void showWarningAlert(String title, String message) {
            // This will be overridden by the actual MainControllerImpl
        }
        
        @Override
        public void showInfoAlert(String title, String message) {
            // This will be overridden by the actual MainControllerImpl
        }
        
        @Override
        public void displayResults(com.arun.xml_converter.model.XmlProcessingResult result) {
            // This will be overridden by the actual MainControllerImpl
        }
        
        @Override
        public void navigateToTag(com.arun.xml_converter.model.XmlTag tag, EditorType editorType) {
            // This will be overridden by the actual MainControllerImpl
        }
        
        @Override
        public void setProcessingState(boolean processing) {
            // This will be overridden by the actual MainControllerImpl
        }
    }
    
    /**
     * Factory for creating CodeEditor instances
     */
    public static class CodeEditorFactory {
        
        public CodeEditor createXmlCodeEditor() {
            return new XmlCodeEditorImpl();
        }
    }
}
