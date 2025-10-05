package com.arun.xml_converter.ui;

import com.arun.xml_converter.config.LoggingConfig;
import com.arun.xml_converter.interfaces.CodeEditor;
import com.arun.xml_converter.interfaces.XmlFormatter;
import com.arun.xml_converter.interfaces.XmlValidator;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.TwoDimensional;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collection;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * XML Code Editor implementation
 * Implements CodeEditor interface following SOLID principles
 */
public class XmlCodeEditorImpl extends CodeArea implements CodeEditor, XmlFormatter {
    
    private static final Logger logger = LoggingConfig.getLogger(XmlCodeEditorImpl.class);
    
    private XmlValidator xmlValidator;
    private XmlFormatter xmlFormatter;
    
    private final XmlSyntaxHighlighter syntaxHighlighter;
    private ExecutorService executor;

    public XmlCodeEditorImpl() {
        this(null, null);
    }
    
    public XmlCodeEditorImpl(XmlValidator xmlValidator, XmlFormatter xmlFormatter) {
        super();
        this.xmlValidator = xmlValidator;
        this.xmlFormatter = xmlFormatter;
        this.syntaxHighlighter = new XmlSyntaxHighlighter();
        this.executor = Executors.newSingleThreadExecutor();
        
        logger.info("Initializing XML Code Editor");
        setupEditor();
        setupSyntaxHighlighting();
        setupAutoFormatting();
        
        // Update visual state when editable property changes
        editableProperty().addListener((obs, wasEditable, isEditable) -> {
            updateEditableState(isEditable);
        });
        
        logger.debug("XML Code Editor initialization completed");
    }

    @Override
    public void setContent(String content) {
        logger.debug("Setting content of length: {}", content != null ? content.length() : 0);
        
        if (content != null && !content.trim().isEmpty()) {
            replaceText(content);
            // Force syntax highlighting after setting content
            Platform.runLater(() -> {
                StyleSpans<Collection<String>> highlighting = syntaxHighlighter.computeHighlighting(getText());
                setStyleSpans(0, highlighting);
            });
        } else {
            clear();
        }
    }

    @Override
    public String getTextContent() {
        return getText();
    }

    @Override
    public void clear() {
        logger.debug("Clearing editor content");
        super.clear();
    }

    @Override
    public void navigateToPosition(int position) {
        logger.debug("Navigating to position: {}", position);
        
        if (position >= 0 && position < getLength()) {
            // Move cursor to position
            moveTo(position);
            
            // Scroll to make the line visible
            int paragraph = offsetToPosition(position, TwoDimensional.Bias.Forward).getMajor();
            showParagraphAtTop(paragraph);
            
            // Request focus
            requestFocus();
        }
    }

    @Override
    public void navigateToPositionAndSelect(int startPos, int endPos) {
        logger.debug("Navigating to position and selecting range: {} - {}", startPos, endPos);
        
        if (startPos >= 0 && endPos <= getLength() && startPos <= endPos) {
            // Move and select
            selectRange(startPos, endPos);
            
            // Scroll to make the line visible
            int paragraph = offsetToPosition(startPos, TwoDimensional.Bias.Forward).getMajor();
            showParagraphAtTop(paragraph);
            
            // Request focus
            requestFocus();
        }
    }

    @Override
    public String formatXml(String xmlContent) throws Exception {
        if (xmlFormatter != null) {
            return xmlFormatter.formatXml(xmlContent);
        } else {
            logger.warn("XmlFormatter not available, returning original content");
            return xmlContent;
        }
    }
    
    @Override
    public String formatXmlCompact(String xmlContent) throws Exception {
        if (xmlFormatter != null) {
            return xmlFormatter.formatXmlCompact(xmlContent);
        } else {
            logger.warn("XmlFormatter not available, returning original content");
            return xmlContent;
        }
    }

    @Override
    public void formatXmlInEditor() {
        logger.debug("Formatting XML in editor");
        
        String text = getText();
        if (text.trim().isEmpty()) {
            logger.warn("Cannot format empty content");
            return;
        }
        
        if (xmlFormatter == null) {
            logger.warn("XmlFormatter not available, skipping formatting");
            return;
        }
        
        try {
            String formatted = xmlFormatter.formatXml(text);
            replaceText(formatted);
            logger.debug("XML formatting in editor completed successfully");
        } catch (Exception e) {
            logger.error("Failed to format XML in editor: {}", e.getMessage());
        }
    }

    @Override
    public void shutdown() {
        logger.info("Shutting down XML Code Editor");
        
        if (executor != null) {
            executor.shutdown();
        }
    }

    /**
     * Validate XML content in the editor
     */
    public boolean isValidXml() {
        String text = getText().trim();
        if (text.isEmpty()) return true;
        
        if (xmlValidator != null) {
            return xmlValidator.isValidXml(text);
        } else {
            logger.warn("XmlValidator not available, assuming valid XML");
            return true;
        }
    }

    /**
     * Set XML content with formatting
     */
    public void setXmlContent(String xml) {
        setContent(xml);
    }

    /**
     * Get XML content
     */
    public String getXmlContent() {
        return getTextContent();
    }

    private void setupEditor() {
        logger.debug("Setting up editor UI components");
        
        // Add line numbers
        setParagraphGraphicFactory(LineNumberFactory.get(this));
        
        // Set font
        setStyle("-fx-font-family: 'Consolas', 'Monaco', 'Courier New', monospace; -fx-font-size: 12px;");
        
        // Enable word wrap
        setWrapText(true);
        
        // Set tab size
        getStyleClass().add("xml-editor");
    }

    private void setupSyntaxHighlighting() {
        logger.debug("Setting up syntax highlighting");
        
        // Highlight syntax when text changes
        multiPlainChanges()
                .successionEnds(Duration.ofMillis(500))
                .retainLatestUntilLater(executor)
                .supplyTask(this::computeHighlightingAsync)
                .awaitLatest(multiPlainChanges())
                .filterMap(t -> {
                    if (t.isSuccess()) {
                        return java.util.Optional.of(t.get());
                    } else {
                        logger.error("Syntax highlighting failed", t.getFailure());
                        return java.util.Optional.empty();
                    }
                })
                .subscribe(this::applyHighlighting);
    }

    private void setupAutoFormatting() {
        logger.debug("Setting up auto-formatting");
        
        // Auto-indent and bracket matching
        addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ENTER) {
                e.consume();
                handleEnterKey();
            } else if (e.getCode() == KeyCode.TAB) {
                handleTabKey(e);
            } else if (e.getCode() == KeyCode.SLASH && e.isControlDown()) {
                e.consume();
                handleToggleComment();
            }
        });
    }

    private Task<StyleSpans<Collection<String>>> computeHighlightingAsync() {
        String text = getText();
        Task<StyleSpans<Collection<String>>> task = new Task<StyleSpans<Collection<String>>>() {
            @Override
            protected StyleSpans<Collection<String>> call() throws Exception {
                return syntaxHighlighter.computeHighlighting(text);
            }
        };
        executor.execute(task);
        return task;
    }

    private void applyHighlighting(StyleSpans<Collection<String>> highlighting) {
        setStyleSpans(0, highlighting);
    }

    private void handleEnterKey() {
        int caretPosition = getCaretPosition();
        int currentParagraph = getCurrentParagraph();
        String currentLine = getParagraph(currentParagraph).getText();
        
        // Calculate indentation from current line
        int indent = 0;
        for (char c : currentLine.toCharArray()) {
            if (c == ' ') indent++;
            else if (c == '\t') indent += 4;
            else break;
        }
        
        // Add extra indent for opening tags (but not self-closing or closing tags)
        String trimmedLine = currentLine.trim();
        if (trimmedLine.matches(".*<[^/!][^>]*[^/]>\\s*") && !trimmedLine.matches(".*</.*>.*")) {
            indent += 2;
        }
        
        // Insert single newline with proper indentation
        String indentString = " ".repeat(Math.max(0, indent));
        insertText(caretPosition, "\n" + indentString);
    }

    private void handleTabKey(KeyEvent e) {
        e.consume();
        insertText(getCaretPosition(), "  "); // Insert 2 spaces instead of tab
    }

    private void handleToggleComment() {
        int selectionStart = getAnchor();
        int selectionEnd = getCaretPosition();
        
        if (selectionStart == selectionEnd) {
            // No selection - comment/uncomment current line
            int currentParagraph = getCurrentParagraph();
            toggleLineComment(currentParagraph);
        } else {
            // Selection exists - comment/uncomment selected lines
            int start = Math.min(selectionStart, selectionEnd);
            int end = Math.max(selectionStart, selectionEnd);
            
            int startParagraph = offsetToPosition(start, TwoDimensional.Bias.Forward).getMajor();
            int endParagraph = offsetToPosition(end, TwoDimensional.Bias.Backward).getMajor();
            
            for (int i = startParagraph; i <= endParagraph; i++) {
                toggleLineComment(i);
            }
        }
    }

    private void toggleLineComment(int paragraphIndex) {
        if (paragraphIndex >= getParagraphs().size()) return;
        
        String line = getParagraph(paragraphIndex).getText();
        String trimmedLine = line.trim();
        
        int lineStart = getAbsolutePosition(paragraphIndex, 0);
        int lineEnd = lineStart + line.length();
        
        if (isLineCommented(trimmedLine)) {
            // Uncomment the line
            String uncommentedLine = uncommentLine(line);
            replaceText(lineStart, lineEnd, uncommentedLine);
        } else {
            // Comment the line
            String commentedLine = commentLine(line);
            replaceText(lineStart, lineEnd, commentedLine);
        }
    }

    private boolean isLineCommented(String trimmedLine) {
        return trimmedLine.startsWith("<!--") && trimmedLine.endsWith("-->");
    }

    private String commentLine(String line) {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return line; // Don't comment empty lines
        }
        
        // Find the indentation
        int indentEnd = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) != ' ' && line.charAt(i) != '\t') {
                indentEnd = i;
                break;
            }
        }
        
        String indent = line.substring(0, indentEnd);
        String content = line.substring(indentEnd);
        
        return indent + "<!-- " + content + " -->";
    }

    private String uncommentLine(String line) {
        String trimmed = line.trim();
        
        if (!isLineCommented(trimmed)) {
            return line; // Not commented, return as is
        }
        
        // Find the indentation
        int indentEnd = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) != ' ' && line.charAt(i) != '\t') {
                indentEnd = i;
                break;
            }
        }
        
        String indent = line.substring(0, indentEnd);
        
        // Remove comment markers
        String content = trimmed;
        if (content.startsWith("<!-- ")) {
            content = content.substring(5); // Remove "<!-- "
        } else if (content.startsWith("<!--")) {
            content = content.substring(4); // Remove "<!--"
        }
        
        if (content.endsWith(" -->")) {
            content = content.substring(0, content.length() - 4); // Remove " -->"
        } else if (content.endsWith("-->")) {
            content = content.substring(0, content.length() - 3); // Remove "-->"
        }
        
        return indent + content;
    }

    /**
     * Update visual state based on editable property
     */
    private void updateEditableState(boolean isEditable) {
        if (isEditable) {
            getStyleClass().remove("read-only");
            setDisable(false);
        } else {
            if (!getStyleClass().contains("read-only")) {
                getStyleClass().add("read-only");
            }
        }
    }
}
