package com.docsassistant.doc;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class GitHubClient {

    private final RestClient restClient;

    public GitHubClient(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("https://raw.githubusercontent.com/xYuvrajx").build();
    }

    public String download(String path) {
        return restClient.get().uri("/" + path).retrieve().body(String.class);
    }
}
