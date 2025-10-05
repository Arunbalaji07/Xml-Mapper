package com.arun.xml_converter.service;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.FileOperations;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;

/**
 * Service for file operations
 * Implements Single Responsibility Principle by focusing only on file I/O
 */
@Service
public class FileOperationsService implements FileOperations {
    
    private static final Logger logger = LoggingConfig.getLogger(FileOperationsService.class);
    
    @Override
    public String loadXmlFromFile(File file) throws Exception {
        logger.info("Loading XML from file: {}", file.getAbsolutePath());
        
        if (file == null || !file.exists()) {
            throw new IllegalArgumentException("File does not exist: " + (file != null ? file.getAbsolutePath() : "null"));
        }
        
        if (!file.canRead()) {
            throw new IllegalArgumentException("Cannot read file: " + file.getAbsolutePath());
        }
        
        try {
            String content = Files.readString(file.toPath());
            logger.debug("Successfully loaded XML content of length: {}", content.length());
            return content;
        } catch (Exception e) {
            logger.error("Failed to load XML from file: {}", file.getAbsolutePath(), e);
            throw new Exception("Failed to load file: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void saveXmlToFile(String xmlContent, File file) throws Exception {
        logger.info("Saving XML to file: {}", file.getAbsolutePath());
        
        if (xmlContent == null) {
            throw new IllegalArgumentException("XML content cannot be null");
        }
        
        if (file == null) {
            throw new IllegalArgumentException("File cannot be null");
        }
        
        try {
            // Create parent directories if they don't exist
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                boolean created = parentDir.mkdirs();
                if (!created) {
                    throw new Exception("Failed to create parent directories");
                }
            }
            
            Files.writeString(file.toPath(), xmlContent);
            logger.debug("Successfully saved XML content of length: {}", xmlContent.length());
        } catch (Exception e) {
            logger.error("Failed to save XML to file: {}", file.getAbsolutePath(), e);
            throw new Exception("Failed to save file: " + e.getMessage(), e);
        }
    }
    
    @Override
    public File showXmlFileChooser(String title, Object parentWindow) {
        logger.debug("Showing file chooser dialog: {}", title);
        
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("XML Files", "*.xml")
        );
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        Stage stage = null;
        if (parentWindow instanceof Stage) {
            stage = (Stage) parentWindow;
        }
        
        File selectedFile = fileChooser.showOpenDialog(stage);
        
        if (selectedFile != null) {
            logger.debug("File selected: {}", selectedFile.getAbsolutePath());
        } else {
            logger.debug("No file selected");
        }
        
        return selectedFile;
    }
    
    /**
     * Show save file chooser dialog
     */
    public File showSaveFileChooser(String title, Object parentWindow) {
        logger.debug("Showing save file chooser dialog: {}", title);
        
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("XML Files", "*.xml")
        );
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        Stage stage = null;
        if (parentWindow instanceof Stage) {
            stage = (Stage) parentWindow;
        }
        
        File selectedFile = fileChooser.showSaveDialog(stage);
        
        if (selectedFile != null) {
            logger.debug("Save file selected: {}", selectedFile.getAbsolutePath());
        } else {
            logger.debug("No save file selected");
        }
        
        return selectedFile;
    }
}
