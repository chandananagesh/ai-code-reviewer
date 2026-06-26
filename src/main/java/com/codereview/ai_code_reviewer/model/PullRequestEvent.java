package com.codereview.ai_code_reviewer.model;

public class PullRequestEvent {
    private String action;
    private PullRequest pull_request;
    private Repository repository;

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public PullRequest getPull_request() { return pull_request; }
    public void setPull_request(PullRequest pull_request) { this.pull_request = pull_request; }
    public Repository getRepository() { return repository; }
    public void setRepository(Repository repository) { this.repository = repository; }

    public static class PullRequest {
        private int number;
        private String title;
        private String diff_url;
        private Head head;

        public int getNumber() { return number; }
        public void setNumber(int number) { this.number = number; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDiff_url() { return diff_url; }
        public void setDiff_url(String diff_url) { this.diff_url = diff_url; }
        public Head getHead() { return head; }
        public void setHead(Head head) { this.head = head; }
    }

    public static class Head {
        private String repo;
        public String getRepo() { return repo; }
        public void setRepo(String repo) { this.repo = repo; }
    }

    public static class Repository {
        private String full_name;
        public String getFull_name() { return full_name; }
        public void setFull_name(String full_name) { this.full_name = full_name; }
    }
}
