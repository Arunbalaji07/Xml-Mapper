package com.arun.xml_converter.interfaces;

import javafx.scene.layout.VBox;

/**
 * Interface for managing XML code editors
 * Follows Single Responsibility Principle - handles only editor-related operations
 */
public interface EditorManager {

    /**
     * Initialize all XML code editors
     */
    void initializeEditors();

    /**
     * Add editors to their respective containers
     *
     * @param rawXmlContainer  Container for raw XML editor
     * @param soapXmlContainer Container for SOAP XML editor
     * @param resultsContainer Container for result XML editor
     */
    void addEditorsToContainers(VBox rawXmlContainer, VBox soapXmlContainer, VBox resultsContainer);

    /**
     * Get the raw XML editor
     *
     * @return CodeEditor instance for raw XML
     */
    CodeEditor getRawXmlEditor();

    /**
     * Get the SOAP XML editor
     *
     * @return CodeEditor instance for SOAP XML
     */
    CodeEditor getSoapXmlEditor();

    /**
     * Get the result XML editor
     *
     * @return CodeEditor instance for result XML
     */
    CodeEditor getResultXmlEditor();

    /**
     * Format XML content in the specified editor
     *
     * @param editorType Type of editor to format
     */
    void formatXmlInEditor(EditorType editorType);

    /**
     * Set the result editor's editable state
     *
     * @param editable Whether the result editor should be editable
     */
    void setResultEditorEditable(boolean editable);

    /**
     * Cleanup all editors
     */
    void cleanup();

    /**
     * Editor types enumeration
     */
    enum EditorType {
        RAW_XML, SOAP_XML, RESULT_XML
    }
}
