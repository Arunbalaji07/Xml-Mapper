package com.arun.xml_converter.ui;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.*;
import com.arun.xml_converter.model.XmlTag;
import javafx.application.Platform;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Implementation of NavigationManager for managing navigation within the application
 * Follows Single Responsibility Principle - handles only navigation-related operations
 */
@Component
public class NavigationManagerImpl implements NavigationManager {
    
    private static final Logger logger = LoggingConfig.getLogger(NavigationManagerImpl.class);
    
    @Autowired
    private NavigationService navigationService;
    
    @Autowired
    private EditorManager editorManager;
    
    @Autowired
    private EventHandlerManager eventHandlerManager;
    
    @Override
    public void setupTabNavigation(TabPane mainTabPane) {
        logger.debug("Setting up tab navigation");
        
        // Disable tab selection by clicking
        mainTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null && newTab.isDisable()) {
                Platform.runLater(() -> mainTabPane.getSelectionModel().select(oldTab));
            }
        });
    }
    
    @Override
    public void navigateToTag(XmlTag tag, UIController.EditorType editorType, 
                             TabPane mainTabPane, Tab rawXmlTab, Tab soapXmlTab, Tab resultsTab) {
        logger.debug("Navigating to tag '{}' in {} editor", tag.getTagName(), editorType);
        
        CodeEditor editor;
        String editorName;
        Tab targetTab;
        
        switch (editorType) {
            case RAW_XML:
                editor = editorManager.getRawXmlEditor();
                editorName = "Raw XML";
                targetTab = rawXmlTab;
                break;
            case SOAP_XML:
                editor = editorManager.getSoapXmlEditor();
                editorName = "SOAP XML";
                targetTab = soapXmlTab;
                break;
            case RESULT_XML:
                editor = editorManager.getResultXmlEditor();
                editorName = "Result XML";
                targetTab = resultsTab;
                break;
            default:
                logger.warn("Unknown editor type: {}", editorType);
                return;
        }
        
        // Navigate to the appropriate tab first
        mainTabPane.getSelectionModel().select(targetTab);
        
        // Navigate to the tag in the editor
        navigationService.navigateToTagInEditor(tag, editor, editorName);
        
        eventHandlerManager.updateStatus("Navigated to <" + tag.getTagName() + "> in " + editorName);
    }
}
