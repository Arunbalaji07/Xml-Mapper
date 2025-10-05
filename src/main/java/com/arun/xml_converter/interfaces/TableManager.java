package com.arun.xml_converter.interfaces;

import com.arun.xml_converter.model.XmlProcessingResult;
import com.arun.xml_converter.model.XmlTag;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Interface for managing unmapped tags tables
 * Follows Single Responsibility Principle - handles only table-related operations
 */
public interface TableManager {

    /**
     * Initialize unmapped tags tables with columns and event handlers
     *
     * @param unmappedSoapTagsTable Table for SOAP XML unmapped tags
     * @param soapTagNameColumn     Column for SOAP tag names
     * @param soapTagValueColumn    Column for SOAP tag values
     * @param soapParentPathColumn  Column for SOAP parent paths
     * @param soapLineNumberColumn  Column for SOAP line numbers
     * @param unmappedRawTagsTable  Table for Raw XML unmapped tags
     * @param rawTagNameColumn      Column for Raw tag names
     * @param rawTagValueColumn     Column for Raw tag values
     * @param rawParentPathColumn   Column for Raw parent paths
     * @param rawLineNumberColumn   Column for Raw line numbers
     * @param navigationCallback    Callback for handling navigation when rows are clicked
     */
    void initializeTables(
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
            NavigationCallback navigationCallback
    );

    /**
     * Display processing results in the tables
     *
     * @param result                 The XML processing result containing unmapped tags
     * @param unmappedSoapStatsLabel Label to display SOAP stats
     * @param unmappedRawStatsLabel  Label to display Raw stats
     * @param mappingStatsLabel      Label to display overall mapping stats
     */
    void displayResults(XmlProcessingResult result,
                        Label unmappedSoapStatsLabel,
                        Label unmappedRawStatsLabel,
                        Label mappingStatsLabel);

    /**
     * Callback interface for navigation when table rows are clicked
     */
    @FunctionalInterface
    interface NavigationCallback {
        void navigateToTag(XmlTag tag, UIController.EditorType editorType);
    }
}
