package com.arun.xml_converter.model;

import java.util.List;

/**
 * Result of XML processing operation
 * Data Transfer Object containing processed XML and statistics
 */
public class XmlProcessingResult {
    private String processedXml;
    private List<XmlTag> unmappedSoapTags;
    private List<XmlTag> unmappedRawTags;
    private int totalTagsProcessed;
    private int mappedTagsCount;
    private int totalSoapTagsCount;
    private int totalRawTagsCount;

    /**
     * Default constructor
     */
    public XmlProcessingResult() {
    }

    /**
     * Constructor for backward compatibility
     *
     * @param processedXml       The processed XML content
     * @param unmappedSoapTags   List of unmapped SOAP tags
     * @param totalTagsProcessed Total number of tags processed
     * @param mappedTagsCount    Number of successfully mapped tags
     */
    public XmlProcessingResult(String processedXml, List<XmlTag> unmappedSoapTags,
                               int totalTagsProcessed, int mappedTagsCount) {
        this.processedXml = processedXml;
        this.unmappedSoapTags = unmappedSoapTags;
        this.unmappedRawTags = new java.util.ArrayList<>(); // Initialize empty list
        this.totalTagsProcessed = totalTagsProcessed;
        this.mappedTagsCount = mappedTagsCount;
    }

    /**
     * Full constructor with both unmapped lists
     *
     * @param processedXml       The processed XML content
     * @param unmappedSoapTags   List of unmapped SOAP tags
     * @param unmappedRawTags    List of unmapped raw tags
     * @param totalTagsProcessed Total number of tags processed
     * @param mappedTagsCount    Number of successfully mapped tags
     */
    public XmlProcessingResult(String processedXml, List<XmlTag> unmappedSoapTags,
                               List<XmlTag> unmappedRawTags, int totalTagsProcessed, int mappedTagsCount) {
        this.processedXml = processedXml;
        this.unmappedSoapTags = unmappedSoapTags;
        this.unmappedRawTags = unmappedRawTags;
        this.totalTagsProcessed = totalTagsProcessed;
        this.mappedTagsCount = mappedTagsCount;
    }

    // Getters and Setters
    public String getProcessedXml() {
        return processedXml;
    }

    public void setProcessedXml(String processedXml) {
        this.processedXml = processedXml;
    }

    /**
     * Get unmapped tags (for backward compatibility)
     *
     * @return List of unmapped SOAP tags
     */
    public List<XmlTag> getUnmappedTags() {
        return unmappedSoapTags;
    }

    /**
     * Set unmapped tags (for backward compatibility)
     *
     * @param unmappedTags List of unmapped tags
     */
    public void setUnmappedTags(List<XmlTag> unmappedTags) {
        this.unmappedSoapTags = unmappedTags;
    }

    public List<XmlTag> getUnmappedSoapTags() {
        return unmappedSoapTags;
    }

    public void setUnmappedSoapTags(List<XmlTag> unmappedSoapTags) {
        this.unmappedSoapTags = unmappedSoapTags;
    }

    public List<XmlTag> getUnmappedRawTags() {
        return unmappedRawTags;
    }

    public void setUnmappedRawTags(List<XmlTag> unmappedRawTags) {
        this.unmappedRawTags = unmappedRawTags;
    }

    public int getTotalTagsProcessed() {
        return totalTagsProcessed;
    }

    public void setTotalTagsProcessed(int totalTagsProcessed) {
        this.totalTagsProcessed = totalTagsProcessed;
    }

    public int getMappedTagsCount() {
        return mappedTagsCount;
    }

    public void setMappedTagsCount(int mappedTagsCount) {
        this.mappedTagsCount = mappedTagsCount;
    }

    /**
     * Get count of unmapped tags (backward compatibility)
     *
     * @return Number of unmapped SOAP tags
     */
    public int getUnmappedTagsCount() {
        return unmappedSoapTags != null ? unmappedSoapTags.size() : 0;
    }

    /**
     * Get count of unmapped SOAP tags
     *
     * @return Number of unmapped SOAP tags
     */
    public int getUnmappedSoapTagsCount() {
        return unmappedSoapTags != null ? unmappedSoapTags.size() : 0;
    }

    /**
     * Get count of unmapped raw tags
     *
     * @return Number of unmapped raw tags
     */
    public int getUnmappedRawTagsCount() {
        return unmappedRawTags != null ? unmappedRawTags.size() : 0;
    }

    /**
     * Get total count of SOAP tags
     *
     * @return Total number of SOAP tags
     */
    public int getTotalSoapTagsCount() {
        return totalSoapTagsCount;
    }

    /**
     * Set total count of SOAP tags
     *
     * @param totalSoapTagsCount Total number of SOAP tags
     */
    public void setTotalSoapTagsCount(int totalSoapTagsCount) {
        this.totalSoapTagsCount = totalSoapTagsCount;
    }

    /**
     * Get total count of raw tags
     *
     * @return Total number of raw tags
     */
    public int getTotalRawTagsCount() {
        return totalRawTagsCount;
    }

    /**
     * Set total count of raw tags
     *
     * @param totalRawTagsCount Total number of raw tags
     */
    public void setTotalRawTagsCount(int totalRawTagsCount) {
        this.totalRawTagsCount = totalRawTagsCount;
    }

    @Override
    public String toString() {
        return "XmlProcessingResult{" +
                "processedXml length=" + (processedXml != null ? processedXml.length() : 0) +
                ", unmappedSoapTags=" + getUnmappedSoapTagsCount() +
                ", unmappedRawTags=" + getUnmappedRawTagsCount() +
                ", totalTagsProcessed=" + totalTagsProcessed +
                ", mappedTagsCount=" + mappedTagsCount +
                '}';
    }
}
