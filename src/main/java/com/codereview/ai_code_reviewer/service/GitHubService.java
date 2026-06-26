package com.codereview.ai_code_reviewer.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class GitHubService {

    @Value("${github.token}")
    private String githubToken;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public String fetchDiff(String diffUrl) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(diffUrl))
                    .header("Authorization", "Bearer " + githubToken)
                    .header("Accept", "application/vnd.github.v3.diff")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return response.body();
            } else {
                System.err.println("GitHub diff fetch error: " + response.statusCode());
                return null;
            }
        } catch (Exception e) {
            System.err.println("Error fetching diff: " + e.getMessage());
            return null;
        }
    }

    public void postComment(String repoFullName, int prNumber, String comment) {
        try {
            String url = "https://api.github.com/repos/" + repoFullName + "/issues/" + prNumber + "/comments";

            String body = "{\"body\": " + toJsonString("🤖 **AI Code Review**\n\n" + comment) + "}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bearer " + githubToken)
                    .header("Accept", "application/vnd.github.v3+json")
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201) {
                System.out.println("✅ Review comment posted successfully!");
            } else {
                System.err.println("Failed to post comment: " + response.statusCode() + " - " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Error posting comment: " + e.getMessage());
        }
    }

    private String toJsonString(String text) {
        return "\"" + text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r") + "\"";
    }
}
