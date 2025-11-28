package com.example.llm;

import com.example.llm.prompts.SmartElementLocator;
import com.example.locator.Locator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author: Navdeep
 * Date: 2025-10-11
 * Time: 6:13 a.m.
 */

public class LLMResponseParser {

    public By parseLocatorFromResponse(String llmResponse) {
        try {
            // Parse JSON response from OpenAI API
            String selector = extractSelectorFromJson(llmResponse);

            // Clean and validate the selector
            selector = cleanSelector(selector);


            // Determine selector type and create appropriate By object
            return createLocator(selector);

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse locator from LLM response: " + e.getMessage(), e);
        }
    }

    private String extractSelectorFromJson(String jsonResponse) {
        try {
            // Parse JSON response
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonResponse);

            // Extract content from choices[0].message.content
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                JsonNode message = choices.get(0).path("message");
                String content = message.path("content").asText().trim();
                return content;
            }

            throw new IllegalArgumentException("Invalid LLM response format");

        } catch (Exception e) {
            // Fallback: try to extract selector using string parsing
            return extractSelectorWithRegex(jsonResponse);
        }
    }

    private String extractSelectorWithRegex(String response) {
        // Common patterns for selectors in LLM responses
        String[] patterns = {
                "```(?:xpath|css)?\\s*(.*?)```",  // Code blocks
                "\"([^\"]*)\"",                    // Quoted strings
                "'([^']*)'",                       // Single quoted strings
                "selector:\\s*(.*)",               // Labeled responses
                //"(//.*|\\..*|\$$.*\$$)"            // XPath/CSS patterns
        };

        for (String pattern : patterns) {
            java.util.regex.Pattern regex = java.util.regex.Pattern.compile(pattern, java.util.regex.Pattern.DOTALL);
            java.util.regex.Matcher matcher = regex.matcher(response);
            if (matcher.find()) {
                String candidate = matcher.group(1).trim();
                if (isValidSelector(candidate)) {
                    return candidate;
                }
            }
        }

        // Last resort: return the entire response cleaned
        return cleanSelector(response);
    }

    private String cleanSelector(String selector) {
        if (selector == null) return null;

        // Remove common LLM artifacts
        selector = selector
                .replaceAll("(?i)^(xpath:|css selector:|\"|'|`|```|``css)", "")
                .replaceAll("(?i)(\"|'|`|```)$", "")
                .replaceAll("\\n", " ")
                .trim();

        // Remove explanatory text before/after selector
        if (selector.contains("The selector is:")) {
            selector = selector.substring(selector.indexOf("The selector is:") + "The selector is:".length());
        }

        return selector.trim();
    }

    public By createLocator(String selector) {
        List<Locator> list = new ArrayList<>();

        if (selector == null || selector.isEmpty()) {
            throw new IllegalArgumentException("Empty selector received from LLM");
        }

        // Determine selector type and create appropriate By object
        if (selector.startsWith("//") || selector.startsWith("./") ||
                selector.startsWith("(") || selector.contains("/")) {

            return By.xpath(selector);
        } else if (selector.startsWith("#") || selector.startsWith(".") ||
                selector.startsWith("[") || selector.contains(">") ||
                selector.contains(":")) {
            return By.cssSelector(selector);
        } else if (selector.startsWith("id=")) {
            return By.id(selector.substring(3));
        } else if (selector.startsWith("name=")) {
            return By.name(selector.substring(5));
        } else if (selector.startsWith("className=")) {
            return By.className(selector.substring(10));
        } else {
            // Default to CSS selector
            return By.cssSelector(selector);
        }
    }

    private boolean isValidSelector(String selector) {
        if (selector == null || selector.isEmpty()) return false;

        // Basic validation rules
        return !selector.toLowerCase().contains("sorry") &&
                !selector.toLowerCase().contains("cannot") &&
                !selector.toLowerCase().contains("unable") &&
                !selector.toLowerCase().contains("error") &&
                (selector.contains("/") || selector.contains(".") ||
                        selector.contains("#") || selector.contains("["));
    }
}

