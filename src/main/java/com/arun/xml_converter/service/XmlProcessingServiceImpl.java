package com.arun.xml_converter.service;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.XmlFormatter;
import com.arun.xml_converter.interfaces.XmlProcessor;
import com.arun.xml_converter.interfaces.XmlValidator;
import com.arun.xml_converter.model.XmlProcessingResult;
import com.arun.xml_converter.model.XmlTag;
import com.arun.xml_converter.util.XmlLineNumberTracker;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for processing XML files and mapping values between raw XML and SOAP XML
 * Implements XmlProcessor interface following SOLID principles
 */
@Service
public class XmlProcessingServiceImpl implements XmlProcessor {

    private static final Logger logger = LoggingConfig.getLogger(XmlProcessingServiceImpl.class);

    @Autowired
    private XmlValidator xmlValidator;

    @Autowired
    private XmlFormatter xmlFormatter;

    @Override
    public XmlProcessingResult processXmlMapping(String rawXml, String soapXml) throws Exception {
        logger.info("Starting XML mapping process");
        logger.debug("Raw XML length: {}, SOAP XML length: {}",
                rawXml != null ? rawXml.length() : 0,
                soapXml != null ? soapXml.length() : 0);

        try {
            // Create line number trackers for both XMLs
            XmlLineNumberTracker rawXmlTracker = new XmlLineNumberTracker(rawXml);
            XmlLineNumberTracker soapXmlTracker = new XmlLineNumberTracker(soapXml);

            // Reset usage tracking for fresh processing
            rawXmlTracker.resetUsageTracking();
            soapXmlTracker.resetUsageTracking();

            ProcessResult result = replaceSoapXmlValuesWithTrackers(soapXml, rawXml, rawXmlTracker, soapXmlTracker);

            // Get unmapped tags directly as XmlTag objects
            List<XmlTag> unmappedSoapTags = result.unmappedSoapTags();
            List<XmlTag> unmappedRawTags = result.unmappedRawTags();

            // Calculate statistics correctly
            int totalSoapTags = countTotalLeafTags(soapXml);
            int totalRawTags = countTotalLeafTags(rawXml);
            int unmappedSoapCount = result.unmappedSoapTags().size();
            int mappedCount = Math.max(0, totalSoapTags - unmappedSoapCount);

            logger.info("XML mapping completed - Total SOAP tags: {}, Total Raw tags: {}, Mapped: {}, Unmapped SOAP: {}, Unmapped Raw: {}",
                    totalSoapTags, totalRawTags, mappedCount, unmappedSoapCount, result.unmappedRawTags().size());

            // Create result with all the necessary data
            XmlProcessingResult processingResult = new XmlProcessingResult(result.finalXml(), unmappedSoapTags, unmappedRawTags, totalSoapTags, mappedCount);
            processingResult.setTotalSoapTagsCount(totalSoapTags);
            processingResult.setTotalRawTagsCount(totalRawTags);
            
            return processingResult;

        } catch (Exception e) {
            logger.error("Error processing XML mapping", e);
            throw new Exception("Error processing XML: " + e.getMessage(), e);
        }
    }

    @Override
    public ProcessResult replaceSoapXmlValues(String soapXml, String rawXml) throws Exception {
        // Create line number trackers
        XmlLineNumberTracker rawXmlTracker = new XmlLineNumberTracker(rawXml);
        XmlLineNumberTracker soapXmlTracker = new XmlLineNumberTracker(soapXml);

        // Reset usage tracking for fresh processing
        rawXmlTracker.resetUsageTracking();
        soapXmlTracker.resetUsageTracking();

        return replaceSoapXmlValuesWithTrackers(soapXml, rawXml, rawXmlTracker, soapXmlTracker);
    }

    /**
     * Replace values in SOAP XML with values from raw XML (with line number trackers)
     */
    private ProcessResult replaceSoapXmlValuesWithTrackers(String soapXml, String rawXml,
                                                           XmlLineNumberTracker rawXmlTracker,
                                                           XmlLineNumberTracker soapXmlTracker) throws Exception {
        logger.debug("Starting SOAP XML value replacement");

        List<XmlTag> unmappedSoapTags = new ArrayList<>();
        List<XmlTag> unmappedRawTags = new ArrayList<>();
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();

        // Clean the XML content before parsing
        String cleanedRawXml = xmlValidator.cleanXmlContent(rawXml.trim());
        String cleanedSoapXml = xmlValidator.cleanXmlContent(soapXml.trim());

        if (cleanedRawXml.isEmpty() || cleanedSoapXml.isEmpty()) {
            throw new Exception("Invalid XML content - no valid XML found after cleaning");
        }

        // Parse raw + soap
        Document rawDoc = builder.parse(new ByteArrayInputStream(cleanedRawXml.getBytes(StandardCharsets.UTF_8)));
        rawDoc.getDocumentElement().normalize();
        Document soapDoc = builder.parse(new ByteArrayInputStream(cleanedSoapXml.getBytes(StandardCharsets.UTF_8)));
        soapDoc.getDocumentElement().normalize();

        logger.debug("Successfully parsed both XML documents");

        // Get all leaf tags with full information including line numbers
        List<XmlTag> rawLeafTags = getAllLeafTagsWithFullInfo(rawDoc.getDocumentElement(), "", rawXmlTracker);
        List<XmlTag> soapLeafTags = getAllLeafTagsWithFullInfo(soapDoc.getDocumentElement(), "", soapXmlTracker);

        logger.debug("Found {} raw leaf tags and {} SOAP leaf tags", rawLeafTags.size(), soapLeafTags.size());

        // Map recursively and collect unmapped SOAP tags
        mapNodesWithUnmappedTracking(rawDoc.getDocumentElement(), soapDoc.getDocumentElement(), unmappedSoapTags, "", soapXmlTracker);

        // Find unmapped raw tags (tags in raw XML that don't exist in SOAP XML)
        for (XmlTag rawTag : rawLeafTags) {
            boolean foundInSoap = soapLeafTags.stream()
                    .anyMatch(soapTag -> rawTag.getTagName().equalsIgnoreCase(soapTag.getTagName()));

            if (!foundInSoap) {
                unmappedRawTags.add(rawTag);
            }
        }

        logger.debug("Found {} unmapped SOAP tags and {} unmapped raw tags",
                unmappedSoapTags.size(), unmappedRawTags.size());

        // Convert SOAP back to string
        String result = documentToString(soapDoc);

        logger.debug("SOAP XML value replacement completed successfully");
        return new ProcessResult(result, unmappedSoapTags, unmappedRawTags);
    }

    /**
     * Convert Document to formatted string with compact output
     */
    private String documentToString(Document document) throws Exception {
        StringWriter writer = new StringWriter();
        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
        transformer.setOutputProperty(OutputKeys.METHOD, "xml");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty(OutputKeys.STANDALONE, "no");
        transformer.transform(new DOMSource(document), new StreamResult(writer));

        // Remove standalone attribute from XML declaration if present
        String result = writer.toString();
        result = result.replaceFirst("\\s+standalone=\"no\"", "");

        // Use compact formatting for processed XML output
        try {
            return xmlFormatter.formatXmlCompact(result);
        } catch (Exception e) {
            logger.warn("Failed to apply compact formatting, returning basic formatted XML", e);
            return result;
        }
    }

    /**
     * Map nodes recursively and track unmapped SOAP tags
     */
    private void mapNodesWithUnmappedTracking(Element rawNode, Element soapNode,
                                              List<XmlTag> unmappedSoapTags, String parentPath,
                                              XmlLineNumberTracker soapXmlTracker) {
        NodeList soapChildren = soapNode.getChildNodes();
        String soapNodeName = soapNode.getLocalName() != null ? soapNode.getLocalName() : soapNode.getNodeName();
        String currentPath = parentPath.isEmpty() ? soapNodeName : parentPath + " > " + soapNodeName;

        for (int i = 0; i < soapChildren.getLength(); i++) {
            Node soapChild = soapChildren.item(i);

            if (soapChild.getNodeType() == Node.ELEMENT_NODE) {
                Element soapElem = (Element) soapChild;
                String soapTag = soapElem.getLocalName() != null ? soapElem.getLocalName() : soapElem.getNodeName();

                Element rawElem = findChildByTag(rawNode, soapTag);

                if (rawElem != null) {
                    if (rawElem.hasChildNodes() && hasElementChildren(rawElem)) {
                        // Recursively map child elements
                        mapNodesWithUnmappedTracking(rawElem, soapElem, unmappedSoapTags, currentPath, soapXmlTracker);
                    } else {
                        // Set text content for leaf nodes
                        String textContent = rawElem.getTextContent().trim();
                        soapElem.setTextContent(textContent);
                        logger.debug("Mapped tag '{}' with value '{}'", soapTag, textContent);
                    }
                } else {
                    // Tag not found in raw XML - clear the value and add to unmapped list
                    String originalValue = soapElem.getTextContent() != null ? soapElem.getTextContent().trim() : "";

                    // Clear the content since no matching tag found in raw XML
                    soapElem.setTextContent("");
                    logger.debug("Cleared value for unmapped SOAP tag '{}' (original value: '{}')", soapTag, originalValue);

                    // Get line number from SOAP XML tracker
                    int lineNumber = soapXmlTracker.findLineNumberInContext(soapTag, originalValue, currentPath);

                    // Add to unmapped list with original value and line number for reporting
                    XmlTag unmappedTag = new XmlTag(soapTag, originalValue, currentPath, currentPath + "/" + soapTag, lineNumber);

                    // Check if already added to avoid duplicates
                    boolean alreadyExists = unmappedSoapTags.stream()
                            .anyMatch(existing -> existing.getTagName().equals(soapTag) &&
                                    existing.getParentPath().equals(currentPath));

                    if (!alreadyExists) {
                        unmappedSoapTags.add(unmappedTag);
                        logger.debug("Added unmapped SOAP tag: {} at path: {} line: {} (value cleared in result)", soapTag, currentPath, lineNumber);
                    }
                }
            }
        }
    }

    /**
     * Find child element by tag name (case-insensitive)
     */
    private Element findChildByTag(Element parent, String tagName) {
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node n = children.item(i);
            if (n.getNodeType() == Node.ELEMENT_NODE) {
                Element e = (Element) n;
                String local = e.getLocalName() != null ? e.getLocalName() : e.getNodeName();
                if (local.equalsIgnoreCase(tagName)) {
                    return e;
                }
            }
        }
        return null;
    }

    /**
     * Check if element has child elements
     */
    private boolean hasElementChildren(Element elem) {
        NodeList children = elem.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i).getNodeType() == Node.ELEMENT_NODE) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get all leaf tags with full information including line numbers
     */
    private List<XmlTag> getAllLeafTagsWithFullInfo(Element element, String parentPath, XmlLineNumberTracker tracker) {
        List<XmlTag> leafTags = new ArrayList<>();
        collectLeafTagsWithFullInfo(element, leafTags, parentPath, tracker);
        return leafTags;
    }

    /**
     * Collect leaf tags recursively with full path information and line numbers
     */
    private void collectLeafTagsWithFullInfo(Element element, List<XmlTag> leafTags, String parentPath, XmlLineNumberTracker tracker) {
        NodeList children = element.getChildNodes();
        boolean hasElementChildren = false;

        // Check if this element has child elements
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i).getNodeType() == Node.ELEMENT_NODE) {
                hasElementChildren = true;
                break;
            }
        }

        String tagName = element.getLocalName() != null ? element.getLocalName() : element.getNodeName();
        String currentPath = parentPath.isEmpty() ? tagName : parentPath + " > " + tagName;

        if (!hasElementChildren) {
            // This is a leaf element
            String value = element.getTextContent() != null ? element.getTextContent().trim() : "";
            int lineNumber = tracker.findLineNumberInContext(tagName, value, parentPath);
            XmlTag xmlTag = new XmlTag(tagName, value, parentPath, currentPath, lineNumber);
            leafTags.add(xmlTag);
        } else {
            // This has child elements, process them recursively
            for (int i = 0; i < children.getLength(); i++) {
                Node child = children.item(i);
                if (child.getNodeType() == Node.ELEMENT_NODE) {
                    collectLeafTagsWithFullInfo((Element) child, leafTags, currentPath, tracker);
                }
            }
        }
    }

    /**
     * Count total leaf tags in XML
     */
    private int countTotalLeafTags(String xml) {
        try {
            String cleanedXml = xmlValidator.cleanXmlContent(xml.trim());
            if (cleanedXml.isEmpty()) {
                return 0;
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(cleanedXml.getBytes(StandardCharsets.UTF_8)));
            return countLeafElements(doc.getDocumentElement());
        } catch (Exception e) {
            logger.error("Error counting leaf tags", e);
            return 0;
        }
    }

    /**
     * Count leaf elements recursively
     */
    private int countLeafElements(Element element) {
        NodeList children = element.getChildNodes();
        boolean hasElementChildren = false;

        // Check if this element has child elements
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i).getNodeType() == Node.ELEMENT_NODE) {
                hasElementChildren = true;
                break;
            }
        }

        if (!hasElementChildren) {
            // This is a leaf element
            return 1;
        } else {
            // This has child elements, count them recursively
            int count = 0;
            for (int i = 0; i < children.getLength(); i++) {
                Node child = children.item(i);
                if (child.getNodeType() == Node.ELEMENT_NODE) {
                    count += countLeafElements((Element) child);
                }
            }
            return count;
        }
    }
}
