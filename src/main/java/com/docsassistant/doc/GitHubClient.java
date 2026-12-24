package com.docsassistant.doc;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class GitHubClient {

    private final RestClient restClient;

    public GitHubClient(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("https://raw.githubusercontent.com/xYuvrajx").build();
    }

    public String download(String path) {
        String content = restClient.get().uri("/" + path).retrieve().body(String.class);
        if (content == null || content.isBlank()) {
            throw new RestClientException("the file is empty");
        }
        return content;
    }
}
