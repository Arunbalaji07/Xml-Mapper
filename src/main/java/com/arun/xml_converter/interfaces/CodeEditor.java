package com.arun.xml_converter.interfaces;

/**
 * Interface for code editor functionality
 * Follows Interface Segregation Principle by separating code editing concerns
 */
public interface CodeEditor {

    /**
     * Set content in the editor
     *
     * @param content The content to set
     */
    void setContent(String content);

    /**
     * Get text content from the editor
     *
     * @return The current text content
     */
    String getTextContent();

    /**
     * Clear all content from the editor
     */
    void clear();

    /**
     * Check if the editor is editable
     *
     * @return true if editable, false otherwise
     */
    boolean isEditable();

    /**
     * Set the editable state of the editor
     *
     * @param editable true to make editable, false to make read-only
     */
    void setEditable(boolean editable);

    /**
     * Navigate to a specific position in the editor
     *
     * @param position The position to navigate to
     */
    void navigateToPosition(int position);

    /**
     * Navigate to a position and select a range
     *
     * @param startPos Start position
     * @param endPos   End position
     */
    void navigateToPositionAndSelect(int startPos, int endPos);

    /**
     * Request focus for the editor
     */
    void requestFocus();

    /**
     * Shutdown the editor and clean up resources
     */
    void shutdown();
}
