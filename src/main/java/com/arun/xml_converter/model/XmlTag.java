package com.arun.xml_converter.model;

import java.util.Objects;

/**
 * Represents an XML tag with its path, value, and parent information
 * Data Transfer Object for XML tag information
 */
public class XmlTag {
    private String tagName;
    private String value;
    private String parentPath;
    private String fullPath;
    private boolean mapped;
    private int lineNumber;

    /**
     * Default constructor
     */
    public XmlTag() {
        this.mapped = false;
        this.lineNumber = -1;
    }

    /**
     * Constructor with all fields
     *
     * @param tagName    The name of the XML tag
     * @param value      The text content of the tag
     * @param parentPath The path to the parent element
     * @param fullPath   The complete path to this element
     */
    public XmlTag(String tagName, String value, String parentPath, String fullPath) {
        this.tagName = tagName;
        this.value = value;
        this.parentPath = parentPath;
        this.fullPath = fullPath;
        this.mapped = false;
        this.lineNumber = -1;
    }

    /**
     * Constructor with line number
     *
     * @param tagName    The name of the XML tag
     * @param value      The text content of the tag
     * @param parentPath The path to the parent element
     * @param fullPath   The complete path to this element
     * @param lineNumber The line number where this tag appears in the XML
     */
    public XmlTag(String tagName, String value, String parentPath, String fullPath, int lineNumber) {
        this.tagName = tagName;
        this.value = value;
        this.parentPath = parentPath;
        this.fullPath = fullPath;
        this.mapped = false;
        this.lineNumber = lineNumber;
    }

    // Getters and Setters
    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getParentPath() {
        return parentPath;
    }

    public void setParentPath(String parentPath) {
        this.parentPath = parentPath;
    }

    public String getFullPath() {
        return fullPath;
    }

    public void setFullPath(String fullPath) {
        this.fullPath = fullPath;
    }

    public boolean isMapped() {
        return mapped;
    }

    public void setMapped(boolean mapped) {
        this.mapped = mapped;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        XmlTag xmlTag = (XmlTag) o;
        return Objects.equals(tagName, xmlTag.tagName) &&
                Objects.equals(parentPath, xmlTag.parentPath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tagName, parentPath);
    }

    @Override
    public String toString() {
        return "XmlTag{" +
                "tagName='" + tagName + '\'' +
                ", value='" + value + '\'' +
                ", parentPath='" + parentPath + '\'' +
                ", fullPath='" + fullPath + '\'' +
                ", mapped=" + mapped +
                '}';
    }
}
