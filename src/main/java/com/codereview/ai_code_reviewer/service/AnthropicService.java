package com.codereview.ai_code_reviewer.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class AnthropicService {

    @Value("${anthropic.api.key}")
    private String apiKey;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public String reviewCode(String diff, String prTitle) {
        try {
            String prompt = """
                You are a senior software engineer doing a code review.
                
                Pull Request: %s
                
                Review this git diff and provide feedback on:
                1. 🐛 Bugs or logic errors
                2. ⚡ Performance concerns  
                3. 🎨 Code style and readability
                4. 🔒 Security issues (if any)
                
                Keep feedback concise, specific, and actionable.
                If the code looks good, say so!
                
                Git Diff:
                %s
                """.formatted(prTitle, diff.length() > 3000 ? diff.substring(0, 3000) + "..." : diff);

            String requestBody = """
                {
                    "model": "claude-haiku-4-5",
                    "max_tokens": 1000,
                    "messages": [
                        {
                            "role": "user",
                            "content": %s
                        }
                    ]
                }
                """.formatted(toJsonString(prompt));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.anthropic.com/v1/messages"))
                    .header("Content-Type", "application/json")
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return extractTextFromResponse(response.body());
            } else {
                System.err.println("Anthropic API error: " + response.statusCode() + " - " + response.body());
                return "Could not generate review at this time. Status: " + response.statusCode();
            }

        } catch (Exception e) {
            System.err.println("Error calling Anthropic API: " + e.getMessage());
            return "Error generating review: " + e.getMessage();
        }
    }

    private String extractTextFromResponse(String jsonResponse) {
        // Simple extraction - find text content between quotes after "text":"
        int textIndex = jsonResponse.indexOf("\"text\":\"");
        if (textIndex == -1) return "Could not parse response";
        
        int start = textIndex + 8;
        int end = jsonResponse.indexOf("\"}]", start);
        if (end == -1) end = jsonResponse.length() - 1;
        
        return jsonResponse.substring(start, end)
                .replace("\\n", "\n")
                .replace("\\\"", "\"")
                .replace("\\/", "/");
    }

    private String toJsonString(String text) {
        return "\"" + text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t") + "\"";
    }
}
