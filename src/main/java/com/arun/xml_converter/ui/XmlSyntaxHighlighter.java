package com.arun.xml_converter.ui;

import com.arun.xml_converter.config.LoggingConfig;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;
import org.slf4j.Logger;

import java.util.Collection;
import java.util.Collections;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * XML syntax highlighting utility
 * Follows Single Responsibility Principle by focusing only on syntax highlighting
 */
public class XmlSyntaxHighlighter {
    
    private static final Logger logger = LoggingConfig.getLogger(XmlSyntaxHighlighter.class);
    
    // XML syntax patterns
    private static final String[] XML_KEYWORDS = {};
    private static final String KEYWORD_PATTERN = "\\b(" + String.join("|", XML_KEYWORDS) + ")\\b";
    private static final String ELEMENT_OPEN_PATTERN = "<[a-zA-Z][a-zA-Z0-9]*(?::[a-zA-Z][a-zA-Z0-9]*)?";
    private static final String ELEMENT_CLOSE_PATTERN = "</[a-zA-Z][a-zA-Z0-9]*(?::[a-zA-Z][a-zA-Z0-9]*)?>";
    private static final String ELEMENT_SELF_CLOSE_PATTERN = "/>";
    private static final String ELEMENT_END_PATTERN = ">";
    private static final String ATTRIBUTE_PATTERN = "\\b[a-zA-Z][a-zA-Z0-9]*(?::[a-zA-Z][a-zA-Z0-9]*)?(?=\\s*=)";
    private static final String STRING_PATTERN = "\"([^\"\\\\]|\\\\.)*\"|'([^'\\\\]|\\\\.)*'";
    private static final String COMMENT_PATTERN = "<!--.*?-->";
    private static final String CDATA_PATTERN = "<!\\[CDATA\\[.*?\\]\\]>";
    private static final String XML_DECLARATION_PATTERN = "<\\?xml.*?\\?>";

    private static final Pattern XML_PATTERN = Pattern.compile(
            "(?<COMMENT>" + COMMENT_PATTERN + ")"
            + "|(?<CDATA>" + CDATA_PATTERN + ")"
            + "|(?<XMLDECL>" + XML_DECLARATION_PATTERN + ")"
            + "|(?<ELEMENTCLOSE>" + ELEMENT_CLOSE_PATTERN + ")"
            + "|(?<ELEMENTSELFCLOSE>" + ELEMENT_SELF_CLOSE_PATTERN + ")"
            + "|(?<ELEMENTOPEN>" + ELEMENT_OPEN_PATTERN + ")"
            + "|(?<ELEMENTEND>" + ELEMENT_END_PATTERN + ")"
            + "|(?<ATTRIBUTE>" + ATTRIBUTE_PATTERN + ")"
            + "|(?<STRING>" + STRING_PATTERN + ")"
            + "|(?<KEYWORD>" + KEYWORD_PATTERN + ")",
            Pattern.DOTALL
    );

    /**
     * Compute syntax highlighting for XML text
     * @param text The XML text to highlight
     * @return StyleSpans for syntax highlighting
     */
    public StyleSpans<Collection<String>> computeHighlighting(String text) {
        logger.debug("Computing syntax highlighting for text of length: {}", text.length());
        
        StyleSpansBuilder<Collection<String>> spansBuilder = new StyleSpansBuilder<>();
        int lastEnd = 0;
        
        // First, find all comments and mark them as priority
        Pattern commentPattern = Pattern.compile("<!--.*?-->", Pattern.DOTALL);
        Matcher commentMatcher = commentPattern.matcher(text);
        
        java.util.List<int[]> commentRanges = new java.util.ArrayList<>();
        while (commentMatcher.find()) {
            commentRanges.add(new int[]{commentMatcher.start(), commentMatcher.end()});
        }
        
        logger.debug("Found {} comment ranges", commentRanges.size());
        
        // Process all matches, but skip content inside comments
        Matcher matcher = XML_PATTERN.matcher(text);
        
        while (matcher.find()) {
            int start = matcher.start();
            int end = matcher.end();
            
            // Check if this match is inside a comment
            boolean insideComment = commentRanges.stream()
                    .anyMatch(range -> start >= range[0] && end <= range[1]);
            
            if (insideComment) {
                continue; // Skip highlighting inside comments
            }
            
            String styleClass = getStyleClass(matcher);
            
            if (styleClass != null) {
                spansBuilder.add(Collections.emptyList(), start - lastEnd);
                spansBuilder.add(Collections.singleton(styleClass), end - start);
                lastEnd = end;
            }
        }
        
        // Add comments with their own styling
        lastEnd = 0;
        StyleSpansBuilder<Collection<String>> finalBuilder = new StyleSpansBuilder<>();
        
        for (int[] commentRange : commentRanges) {
            if (commentRange[0] > lastEnd) {
                // Add non-comment content before this comment
                String beforeComment = text.substring(lastEnd, commentRange[0]);
                StyleSpans<Collection<String>> beforeSpans = highlightNonCommentText(beforeComment);
                finalBuilder.addAll(beforeSpans);
            }
            
            // Add the comment
            finalBuilder.add(Collections.singleton("xml-comment"), commentRange[1] - commentRange[0]);
            lastEnd = commentRange[1];
        }
        
        // Add remaining non-comment content
        if (lastEnd < text.length()) {
            String remaining = text.substring(lastEnd);
            StyleSpans<Collection<String>> remainingSpans = highlightNonCommentText(remaining);
            finalBuilder.addAll(remainingSpans);
        }
        
        logger.debug("Syntax highlighting computation completed");
        return finalBuilder.create();
    }
    
    /**
     * Get CSS style class for matched pattern (including comments)
     */
    private String getStyleClass(Matcher matcher) {
        if (matcher.group("COMMENT") != null) return "xml-comment";
        if (matcher.group("CDATA") != null) return "xml-cdata";
        if (matcher.group("XMLDECL") != null) return "xml-declaration";
        if (matcher.group("ELEMENTCLOSE") != null) return "xml-element";
        if (matcher.group("ELEMENTSELFCLOSE") != null) return "xml-element";
        if (matcher.group("ELEMENTOPEN") != null) return "xml-element";
        if (matcher.group("ELEMENTEND") != null) return "xml-element";
        if (matcher.group("ATTRIBUTE") != null) return "xml-attribute";
        if (matcher.group("STRING") != null) return "xml-string";
        if (matcher.group("KEYWORD") != null) return "xml-keyword";
        return null;
    }
    
    /**
     * Get CSS style class for matched pattern (excluding comments)
     */
    private String getStyleClassNonComment(Matcher matcher) {
        if (matcher.group("CDATA") != null) return "xml-cdata";
        if (matcher.group("XMLDECL") != null) return "xml-declaration";
        if (matcher.group("ELEMENTCLOSE") != null) return "xml-element";
        if (matcher.group("ELEMENTSELFCLOSE") != null) return "xml-element";
        if (matcher.group("ELEMENTOPEN") != null) return "xml-element";
        if (matcher.group("ELEMENTEND") != null) return "xml-element";
        if (matcher.group("ATTRIBUTE") != null) return "xml-attribute";
        if (matcher.group("STRING") != null) return "xml-string";
        if (matcher.group("KEYWORD") != null) return "xml-keyword";
        return null;
    }
    
    /**
     * Highlight non-comment text
     */
    private StyleSpans<Collection<String>> highlightNonCommentText(String text) {
        StyleSpansBuilder<Collection<String>> spansBuilder = new StyleSpansBuilder<>();
        int lastEnd = 0;
        
        // Create pattern without comments
        Pattern nonCommentPattern = Pattern.compile(
            "(?<CDATA>" + CDATA_PATTERN + ")"
            + "|(?<XMLDECL>" + XML_DECLARATION_PATTERN + ")"
            + "|(?<ELEMENTCLOSE>" + ELEMENT_CLOSE_PATTERN + ")"
            + "|(?<ELEMENTSELFCLOSE>" + ELEMENT_SELF_CLOSE_PATTERN + ")"
            + "|(?<ELEMENTOPEN>" + ELEMENT_OPEN_PATTERN + ")"
            + "|(?<ELEMENTEND>" + ELEMENT_END_PATTERN + ")"
            + "|(?<ATTRIBUTE>" + ATTRIBUTE_PATTERN + ")"
            + "|(?<STRING>" + STRING_PATTERN + ")"
            + "|(?<KEYWORD>" + KEYWORD_PATTERN + ")",
            Pattern.DOTALL
        );
        
        Matcher matcher = nonCommentPattern.matcher(text);
        
        while (matcher.find()) {
            String styleClass = getStyleClassNonComment(matcher);
            
            if (styleClass != null) {
                spansBuilder.add(Collections.emptyList(), matcher.start() - lastEnd);
                spansBuilder.add(Collections.singleton(styleClass), matcher.end() - matcher.start());
                lastEnd = matcher.end();
            }
        }
        
        spansBuilder.add(Collections.emptyList(), text.length() - lastEnd);
        return spansBuilder.create();
    }
}
