package com.arun.xml_converter.interfaces;

import java.io.File;

/**
 * Interface for file operations
 * Follows Single Responsibility Principle by focusing on file I/O
 */
public interface FileOperations {

    /**
     * Load XML content from a file
     *
     * @param file The file to load from
     * @return The XML content as string
     * @throws Exception if file loading fails
     */
    String loadXmlFromFile(File file) throws Exception;

    /**
     * Save XML content to a file
     *
     * @param xmlContent The XML content to save
     * @param file       The file to save to
     * @throws Exception if file saving fails
     */
    void saveXmlToFile(String xmlContent, File file) throws Exception;

    /**
     * Show file chooser dialog for XML files
     *
     * @param title        The dialog title
     * @param parentWindow The parent window
     * @return Selected file or null if cancelled
     */
    File showXmlFileChooser(String title, Object parentWindow);
}
