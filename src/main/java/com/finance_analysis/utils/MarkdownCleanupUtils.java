package com.finance_analysis.utils;

import java.util.regex.Pattern;

/**
 * Utility class for cleaning Markdown formatting from text.
 * Used to remove Markdown syntax from LLM responses.
 */
public class MarkdownCleanupUtils {

    // Patterns for Markdown cleanup
    private static final Pattern CODE_BLOCK_WITH_LANG = Pattern.compile("```[a-zA-Z]*", Pattern.MULTILINE);
    private static final Pattern CODE_BLOCK = Pattern.compile("```", Pattern.MULTILINE);
    private static final Pattern MARKDOWN_SYMBOLS = Pattern.compile("[#*`]");
    private static final Pattern ESCAPED_NEWLINE = Pattern.compile("\\\\n");
    private static final Pattern MULTIPLE_NEWLINES = Pattern.compile("\n{2,}");

    /**
     * Private constructor to prevent instantiation
     */
    private MarkdownCleanupUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Removes Markdown formatting from text.
     * This method:
     * 1. Removes code block markers (``` and ```language)
     * 2. Removes Markdown symbols (#, *, `)
     * 3. Converts escaped newlines (\n) to actual newlines
     * 4. Collapses multiple consecutive newlines into single newlines
     * 5. Trims leading and trailing whitespace
     * 
     * @param text the text containing Markdown formatting
     * @return cleaned text without Markdown formatting
     */
    public static String cleanMarkdown(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        String cleaned = text;

        // Remove code blocks with language specifiers (```java, ```json, etc.)
        cleaned = CODE_BLOCK_WITH_LANG.matcher(cleaned).replaceAll("");

        // Remove remaining code block markers
        cleaned = CODE_BLOCK.matcher(cleaned).replaceAll("");

        // Remove Markdown symbols (#, *, `)
        cleaned = MARKDOWN_SYMBOLS.matcher(cleaned).replaceAll("");

        // Convert escaped newlines to actual newlines
        cleaned = ESCAPED_NEWLINE.matcher(cleaned).replaceAll("\n");

        // Collapse multiple newlines into single newlines
        cleaned = MULTIPLE_NEWLINES.matcher(cleaned).replaceAll("\n");

        // Trim whitespace
        return cleaned.trim();
    }

    /**
     * Removes only code block markers from text.
     * Preserves other Markdown formatting.
     * 
     * @param text the text containing code blocks
     * @return text without code block markers
     */
    public static String removeCodeBlocks(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        String cleaned = text;
        cleaned = CODE_BLOCK_WITH_LANG.matcher(cleaned).replaceAll("");
        cleaned = CODE_BLOCK.matcher(cleaned).replaceAll("");
        return cleaned.trim();
    }

    /**
     * Removes only Markdown symbols (#, *, `) from text.
     * Preserves code blocks and newlines.
     * 
     * @param text the text containing Markdown symbols
     * @return text without Markdown symbols
     */
    public static String removeMarkdownSymbols(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        return MARKDOWN_SYMBOLS.matcher(text).replaceAll("");
    }

    /**
     * Normalizes newlines in text.
     * Converts escaped newlines to actual newlines and collapses multiple newlines.
     * 
     * @param text the text to normalize
     * @return text with normalized newlines
     */
    public static String normalizeNewlines(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        String normalized = ESCAPED_NEWLINE.matcher(text).replaceAll("\n");
        normalized = MULTIPLE_NEWLINES.matcher(normalized).replaceAll("\n");
        return normalized.trim();
    }
}
