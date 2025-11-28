package com.example.llm.prompts; /**
 * @author: Navdeep
 * Date: 2025-10-06
 * Time: 10:54 p.m.
 */


import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AITestEnhancer {
    private final String apiKey;
    private final String model;
    private final CloseableHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public AITestEnhancer(String apiKey, String model) {
        this.apiKey = apiKey;
        this.model = model;
        this.httpClient = HttpClients.createDefault();
        this.objectMapper = new ObjectMapper();
    }

    public String callLLM(String prompt) throws IOException {
        HttpPost request = new HttpPost("https://api.openai.com/v1/chat/completions");
        request.setHeader("Authorization", "Bearer " + apiKey);
        request.setHeader("Content-Type", "application/json");

        // Build messages list
        List<Map<String, String>> messages = new ArrayList<>();

        // System message
        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "You are a web automation expert. Generate reliable Selenium locators. Return ONLY the selector without explanations.");
        messages.add(systemMessage);

        // User message
        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);
        messages.add(userMessage);

        // Build complete request body
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", this.model);
        requestBody.put("messages", messages);
        requestBody.put("max_completion_tokens", 150);//max_tokens
        //requestBody.put("temperature", 0.1); only work with gpt 3

        // Convert to JSON string
        String jsonBody = objectMapper.writeValueAsString(requestBody);

        // Debug: Print the JSON to verify it's valid
        System.out.println("Request JSON: " + jsonBody);

        // Set the entity
        request.setEntity(new StringEntity(jsonBody, "UTF-8"));

        // Execute request
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getStatusLine().getStatusCode();
            String responseBody = EntityUtils.toString(response.getEntity());

            System.out.println("Response status: " + statusCode);

            if (statusCode != 200) {
                throw new IOException("OpenAI API Error " + statusCode + ": " + responseBody);
            }

            return responseBody;
        }
    }
}


