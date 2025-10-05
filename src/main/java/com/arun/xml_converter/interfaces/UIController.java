package com.arun.xml_converter.interfaces;

import com.arun.xml_converter.model.XmlProcessingResult;
import com.arun.xml_converter.model.XmlTag;

/**
 * Interface for UI controller operations
 * Follows Interface Segregation Principle by separating UI concerns
 */
public interface UIController {

    /**
     * Update the status message
     *
     * @param message The status message to display
     */
    void updateStatus(String message);

    /**
     * Show error alert dialog
     *
     * @param title   The alert title
     * @param message The error message
     */
    void showErrorAlert(String title, String message);

    /**
     * Show warning alert dialog
     *
     * @param title   The alert title
     * @param message The warning message
     */
    void showWarningAlert(String title, String message);

    /**
     * Show information alert dialog
     *
     * @param title   The alert title
     * @param message The information message
     */
    void showInfoAlert(String title, String message);

    /**
     * Display processing results
     *
     * @param result The XML processing result to display
     */
    void displayResults(XmlProcessingResult result);

    /**
     * Navigate to a specific tag in an editor
     *
     * @param tag        The XML tag to navigate to
     * @param editorType The type of editor (RAW_XML, SOAP_XML, RESULT_XML)
     */
    void navigateToTag(XmlTag tag, EditorType editorType);

    /**
     * Enable or disable UI controls during processing
     *
     * @param processing true if processing is in progress
     */
    void setProcessingState(boolean processing);

    /**
     * Enum for editor types
     */
    enum EditorType {
        RAW_XML, SOAP_XML, RESULT_XML
    }
}
