package com.codereview.ai_code_reviewer.controller;

import com.codereview.ai_code_reviewer.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhook")
public class WebhookController {

    private final ReviewService reviewService;

    public WebhookController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/github")
    public ResponseEntity<String> handleWebhook(
            @RequestHeader(value = "X-GitHub-Event", defaultValue = "ping") String event,
            @RequestBody String payload) {

        System.out.println("Received GitHub event: " + event);

        if ("pull_request".equals(event)) {
            reviewService.processAsync(payload);
        }

        return ResponseEntity.ok("Event received: " + event);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("AI Code Reviewer is running!");
    }
}
