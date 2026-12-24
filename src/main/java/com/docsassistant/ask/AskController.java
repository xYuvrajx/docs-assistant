package com.docsassistant.ask;

import com.docsassistant.ask.AskDto.AskRequest;
import com.docsassistant.ask.AskDto.AskResponse;
import com.docsassistant.doc.DocsProperties;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AskController {

    private static final Logger log = LoggerFactory.getLogger(AskController.class);

    private final AskService askService;
    private final DocsProperties docsProperties;
    private final String apiKey;

    public AskController(AskService askService, DocsProperties docsProperties, @Value("${api-key}") String apiKey) {
        this.askService = askService;
        this.docsProperties = docsProperties;
        this.apiKey = apiKey;
    }

    @PostMapping("/ask")
    public AskResponse ask(@RequestHeader(name = "X-Api-Key", required = false) String key, @Valid @RequestBody AskRequest request) {
        if (apiKey.isBlank() || !apiKey.equals(key)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or wrong API key");
        }
        if (!docsProperties.projects().containsKey(request.project())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown project");
        }

        try {
            return new AskResponse(askService.ask(request.project(), request.question()));
        } catch (RestClientException e) {
            log.warn("Gemini failed: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "The assistant is busy. Try again in a minute.", e);
        }
    }
}
