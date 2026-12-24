package com.docsassistant.doc;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class DocController {

    private final DocIndexer docIndexer;

    public DocController(DocIndexer docIndexer) {
        this.docIndexer = docIndexer;
    }

    @PostMapping("/reindex")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reindex() {
        if (!docIndexer.reindex()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Could not update docs. Try again later.");
        }
    }
}
