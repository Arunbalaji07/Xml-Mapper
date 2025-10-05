package com.arun.xml_converter.ui;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.CodeEditor;
import com.arun.xml_converter.interfaces.EditorManager;
import com.arun.xml_converter.interfaces.XmlFormatter;
import com.arun.xml_converter.interfaces.XmlValidator;
import javafx.application.Platform;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Implementation of EditorManager for managing XML code editors
 * Follows Single Responsibility Principle - handles only editor-related operations
 */
@Component
public class EditorManagerImpl implements EditorManager {
    
    private static final Logger logger = LoggingConfig.getLogger(EditorManagerImpl.class);
    
    @Autowired
    private XmlValidator xmlValidator;
    
    @Autowired
    private XmlFormatter xmlFormatter;
    
    private CodeEditor rawXmlEditor;
    private CodeEditor soapXmlEditor;
    private CodeEditor resultXmlEditor;
    
    @Override
    public void initializeEditors() {
        logger.debug("Initializing XML code editors");
        
        try {
            // Create code editors (not managed by Spring to avoid conflicts)
            rawXmlEditor = createCodeEditor("Raw XML Editor");
            soapXmlEditor = createCodeEditor("SOAP XML Editor");
            resultXmlEditor = createCodeEditor("Result XML Editor");
            
            // Make result editor initially read-only
            resultXmlEditor.setEditable(false);
            
            // Set placeholder text
            rawXmlEditor.setContent("<!-- Enter your raw XML here -->");
            soapXmlEditor.setContent("<!-- Enter your SOAP XML template here -->");
            
            logger.debug("XML code editors initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize XML code editors", e);
            throw new RuntimeException("Failed to initialize code editors", e);
        }
    }
    
    @Override
    public void addEditorsToContainers(VBox rawXmlContainer, VBox soapXmlContainer, VBox resultsContainer) {
        logger.debug("Adding editors to containers");
        
        Platform.runLater(() -> {
            addEditorToContainer(rawXmlContainer, rawXmlEditor, "Raw XML");
            addEditorToContainer(soapXmlContainer, soapXmlEditor, "SOAP XML");
            addEditorToContainer(resultsContainer, resultXmlEditor, "Result XML");
        });
    }
    
    @Override
    public CodeEditor getRawXmlEditor() {
        return rawXmlEditor;
    }
    
    @Override
    public CodeEditor getSoapXmlEditor() {
        return soapXmlEditor;
    }
    
    @Override
    public CodeEditor getResultXmlEditor() {
        return resultXmlEditor;
    }
    
    @Override
    public void formatXmlInEditor(EditorType editorType) {
        logger.debug("Formatting XML in {} editor", editorType);
        
        CodeEditor editor = getEditorByType(editorType);
        if (editor instanceof XmlCodeEditorImpl) {
            ((XmlCodeEditorImpl) editor).formatXmlInEditor();
            logger.debug("{} XML formatted successfully", editorType);
        } else {
            logger.warn("Cannot format XML - editor is not an XmlCodeEditorImpl instance");
        }
    }
    
    @Override
    public void setResultEditorEditable(boolean editable) {
        logger.debug("Setting result editor editable state: {}", editable);
        
        if (resultXmlEditor != null) {
            resultXmlEditor.setEditable(editable);
        }
    }
    
    @Override
    public void cleanup() {
        logger.info("Cleaning up editor manager resources");
        
        if (rawXmlEditor != null) {
            rawXmlEditor.shutdown();
        }
        if (soapXmlEditor != null) {
            soapXmlEditor.shutdown();
        }
        if (resultXmlEditor != null) {
            resultXmlEditor.shutdown();
        }
        
        logger.info("Editor manager cleanup completed");
    }
    
    /**
     * Create a new code editor instance with injected dependencies
     */
    private CodeEditor createCodeEditor(String name) {
        logger.debug("Creating code editor: {}", name);
        return new XmlCodeEditorImpl(xmlValidator, xmlFormatter);
    }
    
    /**
     * Safely add editor to container, avoiding duplicates
     */
    private void addEditorToContainer(VBox container, CodeEditor editor, String editorName) {
        if (container != null && editor instanceof XmlCodeEditorImpl) {
            XmlCodeEditorImpl editorImpl = (XmlCodeEditorImpl) editor;
            
            // Check if editor is already added to avoid duplicates
            if (!container.getChildren().contains(editorImpl)) {
                try {
                    // Add at index 1 (after the toolbar)
                    if (container.getChildren().size() > 1) {
                        container.getChildren().add(1, editorImpl);
                    } else {
                        container.getChildren().add(editorImpl);
                    }
                    VBox.setVgrow(editorImpl, Priority.ALWAYS);
                    logger.debug("Successfully added {} editor to container", editorName);
                } catch (Exception e) {
                    logger.error("Failed to add {} editor to container", editorName, e);
                }
            } else {
                logger.debug("{} editor already exists in container", editorName);
            }
        }
    }
    
    /**
     * Get editor by type
     */
    private CodeEditor getEditorByType(EditorType editorType) {
        switch (editorType) {
            case RAW_XML:
                return rawXmlEditor;
            case SOAP_XML:
                return soapXmlEditor;
            case RESULT_XML:
                return resultXmlEditor;
            default:
                throw new IllegalArgumentException("Unknown editor type: " + editorType);
        }
    }
}
