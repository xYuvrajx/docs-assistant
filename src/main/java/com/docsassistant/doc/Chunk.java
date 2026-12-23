package com.docsassistant.doc;

// a small piece of a doc and the heading above it
public record Chunk(String path, String heading, String text) {
}
