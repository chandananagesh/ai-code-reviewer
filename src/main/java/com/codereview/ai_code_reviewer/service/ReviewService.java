package com.codereview.ai_code_reviewer.service;

import com.codereview.ai_code_reviewer.model.PullRequestEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ReviewService {

    // Thread pool - handles 10 concurrent PRs without blocking
    private final ExecutorService threadPool = Executors.newFixedThreadPool(10);
    private final AtomicInteger reviewCount = new AtomicInteger(0);

    private final GitHubService gitHubService;
    private final AnthropicService anthropicService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ReviewService(GitHubService gitHubService, AnthropicService anthropicService) {
        this.gitHubService = gitHubService;
        this.anthropicService = anthropicService;
    }

    public void processAsync(String payload) {
        // Submit to thread pool - non-blocking, handles concurrency
        threadPool.submit(() -> {
            try {
                PullRequestEvent event = objectMapper.readValue(payload, PullRequestEvent.class);

                // Only process when PR is opened or updated
                if (!"opened".equals(event.getAction()) && !"synchronize".equals(event.getAction())) {
                    System.out.println("Skipping PR action: " + event.getAction());
                    return;
                }

                int count = reviewCount.incrementAndGet();
                String prTitle = event.getPull_request().getTitle();
                int prNumber = event.getPull_request().getNumber();
                String repoName = event.getRepository().getFull_name();
                String diffUrl = event.getPull_request().getDiff_url();

                System.out.println("🔍 Processing PR #" + prNumber + ": " + prTitle);
                System.out.println("📊 Total reviews processed: " + count);

                // Step 1: Fetch the diff from GitHub
                String diff = gitHubService.fetchDiff(diffUrl);
                if (diff == null || diff.isEmpty()) {
                    System.err.println("Could not fetch diff for PR #" + prNumber);
                    return;
                }

                System.out.println("📝 Diff fetched (" + diff.length() + " chars), sending to Claude...");

                // Step 2: Send diff to Claude for review
                String review = anthropicService.reviewCode(diff, prTitle);

                System.out.println("✨ Review generated, posting to GitHub...");

                // Step 3: Post review back to GitHub PR
                gitHubService.postComment(repoName, prNumber, review);

            } catch (Exception e) {
                System.err.println("Error processing PR: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    public int getReviewCount() {
        return reviewCount.get();
    }
}
