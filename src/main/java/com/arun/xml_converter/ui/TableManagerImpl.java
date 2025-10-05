package com.arun.xml_converter.ui;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.TableManager;
import com.arun.xml_converter.interfaces.UIController;
import com.arun.xml_converter.model.XmlProcessingResult;
import com.arun.xml_converter.model.XmlTag;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

/**
 * Implementation of TableManager for managing unmapped tags tables
 * Follows Single Responsibility Principle - handles only table-related operations
 */
@Component
public class TableManagerImpl implements TableManager {

    private static final Logger logger = LoggingConfig.getLogger(TableManagerImpl.class);

    @Override
    public void initializeTables(
            TableView<XmlTag> unmappedSoapTagsTable,
            TableColumn<XmlTag, String> soapTagNameColumn,
            TableColumn<XmlTag, String> soapTagValueColumn,
            TableColumn<XmlTag, String> soapParentPathColumn,
            TableColumn<XmlTag, Integer> soapLineNumberColumn,
            TableView<XmlTag> unmappedRawTagsTable,
            TableColumn<XmlTag, String> rawTagNameColumn,
            TableColumn<XmlTag, String> rawTagValueColumn,
            TableColumn<XmlTag, String> rawParentPathColumn,
            TableColumn<XmlTag, Integer> rawLineNumberColumn,
            NavigationCallback navigationCallback) {

        logger.debug("Initializing unmapped tags tables");

        // Store table references for later data population
        this.soapTagsTable = unmappedSoapTagsTable;
        this.rawTagsTable = unmappedRawTagsTable;

        // Setup SOAP unmapped tags table
        if (unmappedSoapTagsTable != null) {
            setupSoapTable(unmappedSoapTagsTable, soapTagNameColumn, soapTagValueColumn,
                    soapParentPathColumn, soapLineNumberColumn, navigationCallback);
        }

        // Setup Raw unmapped tags table
        if (unmappedRawTagsTable != null) {
            setupRawTable(unmappedRawTagsTable, rawTagNameColumn, rawTagValueColumn,
                    rawParentPathColumn, rawLineNumberColumn, navigationCallback);
        }

        logger.debug("Unmapped tags tables initialized successfully");
    }

    // Store table references for data population
    private TableView<XmlTag> soapTagsTable;
    private TableView<XmlTag> rawTagsTable;

    @Override
    public void displayResults(XmlProcessingResult result,
                               Label unmappedSoapStatsLabel,
                               Label unmappedRawStatsLabel,
                               Label mappingStatsLabel) {

        logger.debug("Displaying processing results in tables");

        Platform.runLater(() -> {
            // Populate SOAP unmapped tags table
            if (soapTagsTable != null && result.getUnmappedSoapTags() != null) {
                ObservableList<XmlTag> soapTags = FXCollections.observableArrayList(result.getUnmappedSoapTags());
                soapTagsTable.setItems(soapTags);
                logger.debug("Populated SOAP tags table with {} items", soapTags.size());
            }

            // Populate Raw unmapped tags table
            if (rawTagsTable != null && result.getUnmappedRawTags() != null) {
                ObservableList<XmlTag> rawTags = FXCollections.observableArrayList(result.getUnmappedRawTags());
                rawTagsTable.setItems(rawTags);
                logger.debug("Populated Raw tags table with {} items", rawTags.size());
            }

            // Update unmapped SOAP tags stats
            if (unmappedSoapStatsLabel != null) {
                int soapCount = result.getUnmappedSoapTags().size();
                unmappedSoapStatsLabel.setText(String.format("Tags in SOAP XML not found in Raw XML (%d tags)", soapCount));
            }

            // Update unmapped Raw tags stats
            if (unmappedRawStatsLabel != null) {
                int rawCount = result.getUnmappedRawTags().size();
                unmappedRawStatsLabel.setText(String.format("Tags in Raw XML not found in SOAP XML (%d tags)", rawCount));
            }

            // Update overall mapping stats with detailed information
            if (mappingStatsLabel != null) {
                int totalMapped = result.getMappedTagsCount();
                int soapUnmapped = result.getUnmappedSoapTagsCount();
                int rawUnmapped = result.getUnmappedRawTagsCount();
                int totalSoapTags = result.getTotalSoapTagsCount();
                int totalRawTags = result.getTotalRawTagsCount();

                // Calculate total tags correctly
                int totalTags = totalMapped + soapUnmapped + rawUnmapped;

                // Calculate percentages correctly:
                // - Overall mapping percentage based on total tags
                // - SOAP unmapped percentage based on total SOAP tags
                // - Raw unmapped percentage based on total Raw tags
                double mappingPercentage = totalTags > 0 ? (double) totalMapped / totalTags * 100 : 0;
                double soapUnmappedPercentage = totalSoapTags > 0 ? (double) soapUnmapped / totalSoapTags * 100 : 0;
                double rawUnmappedPercentage = totalRawTags > 0 ? (double) rawUnmapped / totalRawTags * 100 : 0;

                // Create comprehensive statistics text with success rate
                String successRating = mappingPercentage >= 80 ? "Excellent" :
                        mappingPercentage >= 60 ? "Good" :
                                mappingPercentage >= 40 ? "Fair" : "Poor";

                String statsText = String.format(
                        "Mapping Statistics: %d/%d tags mapped (%.1f%% - %s) | " +
                                "SOAP Unmapped: %d/%d (%.1f%%) | Raw Unmapped: %d/%d (%.1f%%) | " +
                                "Total Tags: %d | Success Rate: %s",
                        totalMapped, totalTags, mappingPercentage, successRating,
                        soapUnmapped, totalSoapTags, soapUnmappedPercentage,
                        rawUnmapped, totalRawTags, rawUnmappedPercentage,
                        totalTags, successRating
                );

                mappingStatsLabel.setText(statsText);

                // Dynamically change color based on success rate
                setDynamicStatsColor(mappingStatsLabel, mappingPercentage, successRating);
            }
        });

        logger.debug("Processing results displayed successfully");
    }

    /**
     * Set dynamic color for statistics label based on success rate
     */
    private void setDynamicStatsColor(Label statsLabel, double percentage, String rating) {
        if (statsLabel == null) return;

        String color;
        String backgroundColor;

        // Define colors based on success rate
        if (percentage >= 80) {
            // Excellent - Green
            color = "#155724";           // Dark green text
            backgroundColor = "#d4edda"; // Light green background
        } else if (percentage >= 60) {
            // Good - Blue
            color = "#004085";           // Dark blue text  
            backgroundColor = "#cce7ff"; // Light blue background
        } else if (percentage >= 40) {
            // Fair - Orange
            color = "#856404";           // Dark orange text
            backgroundColor = "#fff3cd"; // Light orange background
        } else {
            // Poor - Red
            color = "#721c24";           // Dark red text
            backgroundColor = "#f8d7da"; // Light red background
        }

        // Apply the styling
        String style = String.format(
                "-fx-text-fill: %s; " +
                        "-fx-background-color: %s; " +
                        "-fx-padding: 8px 12px; " +
                        "-fx-background-radius: 4px; " +
                        "-fx-border-radius: 4px; " +
                        "-fx-border-color: %s; " +
                        "-fx-border-width: 1px; " +
                        "-fx-font-weight: bold;",
                color, backgroundColor, color
        );

        statsLabel.setStyle(style);

        logger.debug("Applied dynamic color styling for {}% success rate ({}): text={}, background={}",
                percentage, rating, color, backgroundColor);
    }

    /**
     * Setup SOAP unmapped tags table
     */
    private void setupSoapTable(TableView<XmlTag> table,
                                TableColumn<XmlTag, String> tagNameColumn,
                                TableColumn<XmlTag, String> tagValueColumn,
                                TableColumn<XmlTag, String> parentPathColumn,
                                TableColumn<XmlTag, Integer> lineNumberColumn,
                                NavigationCallback navigationCallback) {

        tagNameColumn.setCellValueFactory(new PropertyValueFactory<>("tagName"));
        tagValueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
        parentPathColumn.setCellValueFactory(new PropertyValueFactory<>("parentPath"));
        lineNumberColumn.setCellValueFactory(new PropertyValueFactory<>("lineNumber"));

        // Custom cell factory for value column to show "null" for empty values
        tagValueColumn.setCellFactory(column -> new TableCell<XmlTag, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else if (item.trim().isEmpty()) {
                    setText("null");
                    setStyle("-fx-text-fill: #888888; -fx-font-style: italic;");
                } else {
                    setText(item);
                    setStyle("");
                }
            }
        });

        // Custom cell factory for line number column
        lineNumberColumn.setCellFactory(column -> new TableCell<XmlTag, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setAlignment(javafx.geometry.Pos.CENTER);
                } else if (item == -1) {
                    setText("-");
                    setStyle("-fx-text-fill: #888888; -fx-font-style: italic; -fx-alignment: center;");
                    setAlignment(javafx.geometry.Pos.CENTER);
                } else {
                    setText(String.valueOf(item));
                    setStyle("-fx-text-fill: #0066cc; -fx-font-weight: bold; -fx-alignment: center;");
                    setAlignment(javafx.geometry.Pos.CENTER);
                }
            }
        });

        // Add click handler for navigation
        table.setRowFactory(tv -> {
            TableRow<XmlTag> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 1 && !row.isEmpty()) {
                    XmlTag tag = row.getItem();
                    navigationCallback.navigateToTag(tag, UIController.EditorType.SOAP_XML);
                }
            });
            return row;
        });
    }

    /**
     * Setup Raw unmapped tags table
     */
    private void setupRawTable(TableView<XmlTag> table,
                               TableColumn<XmlTag, String> tagNameColumn,
                               TableColumn<XmlTag, String> tagValueColumn,
                               TableColumn<XmlTag, String> parentPathColumn,
                               TableColumn<XmlTag, Integer> lineNumberColumn,
                               NavigationCallback navigationCallback) {

        tagNameColumn.setCellValueFactory(new PropertyValueFactory<>("tagName"));
        tagValueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
        parentPathColumn.setCellValueFactory(new PropertyValueFactory<>("parentPath"));
        lineNumberColumn.setCellValueFactory(new PropertyValueFactory<>("lineNumber"));

        // Custom cell factory for value column to show "null" for empty values
        tagValueColumn.setCellFactory(column -> new TableCell<XmlTag, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else if (item.trim().isEmpty()) {
                    setText("null");
                    setStyle("-fx-text-fill: #888888; -fx-font-style: italic;");
                } else {
                    setText(item);
                    setStyle("");
                }
            }
        });

        // Custom cell factory for line number column
        lineNumberColumn.setCellFactory(column -> new TableCell<XmlTag, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setAlignment(javafx.geometry.Pos.CENTER);
                } else if (item == -1) {
                    setText("-");
                    setStyle("-fx-text-fill: #888888; -fx-font-style: italic; -fx-alignment: center;");
                    setAlignment(javafx.geometry.Pos.CENTER);
                } else {
                    setText(String.valueOf(item));
                    setStyle("-fx-text-fill: #0066cc; -fx-font-weight: bold; -fx-alignment: center;");
                    setAlignment(javafx.geometry.Pos.CENTER);
                }
            }
        });

        // Add click handler for navigation
        table.setRowFactory(tv -> {
            TableRow<XmlTag> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 1 && !row.isEmpty()) {
                    XmlTag tag = row.getItem();
                    navigationCallback.navigateToTag(tag, UIController.EditorType.RAW_XML);
                }
            });
            return row;
        });
    }
}
