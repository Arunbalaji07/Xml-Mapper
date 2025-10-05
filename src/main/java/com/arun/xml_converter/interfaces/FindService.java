package com.arun.xml_converter.interfaces;

import javafx.stage.Stage;

/**
 * Interface for find/search functionality in XML editors
 * Follows Single Responsibility Principle - handles only search-related operations
 */
public interface FindService {
    
    /**
     * Show find dialog for the currently active editor
     * @param primaryStage The primary stage for dialog positioning
     */
    void showFindDialog(Stage primaryStage);
    
    /**
     * Find next occurrence of the search term
     * @param searchTerm The term to search for
     * @param matchCase Whether to match case
     * @param wholeWord Whether to match whole words only
     * @param useRegex Whether to use regular expressions
     * @return true if found, false otherwise
     */
    boolean findNext(String searchTerm, boolean matchCase, boolean wholeWord, boolean useRegex);
    
    /**
     * Find previous occurrence of the search term
     * @param searchTerm The term to search for
     * @param matchCase Whether to match case
     * @param wholeWord Whether to match whole words only
     * @param useRegex Whether to use regular expressions
     * @return true if found, false otherwise
     */
    boolean findPrevious(String searchTerm, boolean matchCase, boolean wholeWord, boolean useRegex);
    
    /**
     * Replace current selection with replacement text
     * @param replacementText The text to replace with
     * @return true if replaced, false otherwise
     */
    boolean replace(String replacementText);
    
    /**
     * Replace all occurrences of search term with replacement text
     * @param searchTerm The term to search for
     * @param replacementText The text to replace with
     * @param matchCase Whether to match case
     * @param wholeWord Whether to match whole words only
     * @param useRegex Whether to use regular expressions
     * @return number of replacements made
     */
    int replaceAll(String searchTerm, String replacementText, boolean matchCase, boolean wholeWord, boolean useRegex);
    
    /**
     * Count total occurrences of search term
     * @param searchTerm The term to search for
     * @param matchCase Whether to match case
     * @param wholeWord Whether to match whole words only
     * @param useRegex Whether to use regular expressions
     * @return number of occurrences found
     */
    int countOccurrences(String searchTerm, boolean matchCase, boolean wholeWord, boolean useRegex);
    
    /**
     * Set the active editor for search operations
     * @param editorType The type of editor to search in
     */
    void setActiveEditor(EditorManager.EditorType editorType);
    
    /**
     * Close the find dialog if open
     */
    void closeFindDialog();
}
