package com.docsassistant.doc;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class DocController {

    private final DocIndexer docIndexer;
    private final String apiKey;

    public DocController(DocIndexer docIndexer, @Value("${api-key}") String apiKey) {
        this.docIndexer = docIndexer;
        this.apiKey = apiKey;
    }

    @PostMapping("/reindex")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reindex(@RequestHeader(name = "X-Api-Key", required = false) String key) {
        if (apiKey.isBlank() || !apiKey.equals(key)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or wrong API key");
        }

        if (!docIndexer.reindex()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Could not update docs. Try again later.");
        }
    }
}
