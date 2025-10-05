package com.arun.xml_converter.interfaces;

import com.arun.xml_converter.model.XmlTag;

/**
 * Interface for navigation operations within XML editors
 * Follows Dependency Inversion Principle by providing abstraction for navigation logic
 */
public interface NavigationService {

    /**
     * Navigate to a specific XML tag within an editor
     *
     * @param tag        The XML tag to navigate to
     * @param editor     The code editor to navigate within
     * @param editorName The name of the editor for logging purposes
     */
    void navigateToTagInEditor(XmlTag tag, CodeEditor editor, String editorName);

    /**
     * Find and highlight a specific tag in the editor content
     *
     * @param tagName    The name of the tag to find
     * @param editor     The code editor to search within
     * @param editorName The name of the editor for logging purposes
     * @return true if tag was found and highlighted, false otherwise
     */
    boolean findAndHighlightTag(String tagName, CodeEditor editor, String editorName);

    /**
     * Navigate to a specific line number in the editor
     *
     * @param lineNumber The line number to navigate to (1-based)
     * @param editor     The code editor to navigate within
     * @param editorName The name of the editor for logging purposes
     * @return true if navigation was successful, false otherwise
     */
    boolean navigateToLine(int lineNumber, CodeEditor editor, String editorName);

    /**
     * Search for text within the editor and navigate to first occurrence
     *
     * @param searchText The text to search for
     * @param editor     The code editor to search within
     * @param editorName The name of the editor for logging purposes
     * @return true if text was found and navigated to, false otherwise
     */
    boolean searchAndNavigate(String searchText, CodeEditor editor, String editorName);
}
