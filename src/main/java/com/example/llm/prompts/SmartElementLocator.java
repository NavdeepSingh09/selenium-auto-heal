package com.example.llm.prompts;


import com.example.llm.LLMResponseParser;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.io.IOException;

/**
 * @author: Navdeep
 * Date: 2025-10-11
 * Time: 5:54 a.m.
 */

public class SmartElementLocator {
    private WebDriver driver;
    private AITestEnhancer aiEnhancer;
    private LLMResponseParser responseParser;

    public SmartElementLocator(WebDriver driver, AITestEnhancer aiEnhancer) {
        this.driver = driver;
        this.aiEnhancer = aiEnhancer;
        this.responseParser = new LLMResponseParser();
    }

    public By generateSmartLocator(String elementDescription) throws IOException {
        String pageSource = driver.getPageSource();

        // Improved prompt for better results
        String prompt = String.format(
                "You are a web automation expert. Given this HTML snippet and element description '%s', " +
                        "generate the most reliable and stable XPath or CSS selector. \n" +
                        "RULES:\n" +
                        "1. Prefer IDs, data-testid, or unique attributes\n" +
                        "2. Avoid indexes and position-based selectors\n" +
                        "3. Make it resilient to minor DOM changes\n" +
                        "4. Return ONLY the selector without any explanations\n" +
                        "5. If unsure, provide the most specific CSS selector\n\n" +
                        "HTML snippet: %s",
                elementDescription,
                extractRelevantHTML(pageSource, elementDescription)
        );

        String response = aiEnhancer.callLLM(prompt);
        return responseParser.parseLocatorFromResponse(response);
    }

    private String extractRelevantHTML(String fullPageSource, String elementDescription) {
        // Extract relevant portion of HTML to reduce token usage
        // Focus on body content and limit size
        String bodyContent = extractBodyContent(fullPageSource);
        return bodyContent.length() > 3000 ?
                bodyContent.substring(0, 3000) + "..." :
                bodyContent;
    }

    private String extractBodyContent(String html) {
        // Simple extraction of content between <body> tags
        int bodyStart = html.indexOf("<body");
        if (bodyStart == -1) return html;

        bodyStart = html.indexOf(">", bodyStart) + 1;
        int bodyEnd = html.indexOf("</body>");

        if (bodyEnd == -1) return html.substring(bodyStart);
        return html.substring(bodyStart, bodyEnd);
    }

    public WebElement findElementSmart(String description) throws IOException {
        By locator = locatorBy(description);
        System.out.println("Refined locator: "+ locator.toString());
        return driver.findElement(locator);
    }

    // Additional method with fallback options
    public WebElement findElementSmartWithFallback(String description, By fallbackLocator) throws IOException {
        try {
            return findElementSmart(description);
        } catch (Exception e) {
            System.out.println("AI locator failed, using fallback: " + e.getMessage());
            return driver.findElement(fallbackLocator);
        }
    }

    public By locatorBy(String description) throws IOException {
        return generateSmartLocator(description);
    }
}


