package com.arun.xml_converter.interfaces;

import com.arun.xml_converter.model.XmlTag;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/**
 * Interface for managing navigation within the application
 * Follows Single Responsibility Principle - handles only navigation-related operations
 */
public interface NavigationManager {

    /**
     * Setup tab navigation behavior
     *
     * @param mainTabPane The main tab pane
     */
    void setupTabNavigation(TabPane mainTabPane);

    /**
     * Navigate to a specific tag in the appropriate editor
     *
     * @param tag         The XML tag to navigate to
     * @param editorType  The type of editor containing the tag
     * @param mainTabPane The main tab pane for tab switching
     * @param rawXmlTab   The raw XML tab
     * @param soapXmlTab  The SOAP XML tab
     * @param resultsTab  The results tab
     */
    void navigateToTag(XmlTag tag, UIController.EditorType editorType,
                       TabPane mainTabPane, Tab rawXmlTab, Tab soapXmlTab, Tab resultsTab);
}
