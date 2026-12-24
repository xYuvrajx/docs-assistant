package com.docsassistant.gemini;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String embeddingModel;
    private final String answerModel;

    public GeminiClient(RestClient.Builder builder,
                        ObjectMapper objectMapper,
                        @Value("${gemini.api-key}") String apiKey,
                        @Value("${gemini.embedding-model}") String embeddingModel,
                        @Value("${gemini.answer-model}") String answerModel) {
        this.restClient = builder
                .baseUrl("https://generativelanguage.googleapis.com/v1beta/models")
                .defaultHeader("x-goog-api-key", apiKey)
                .build();
        this.objectMapper = objectMapper;
        this.embeddingModel = embeddingModel;
        this.answerModel = answerModel;
    }

    // turns a text into 768 numbers that stand for its meaning
    public float[] embed(String text) {
        Map<String, Object> body = Map.of("content", content(text), "outputDimensionality", 768);

        JsonNode response = post(embeddingModel + ":embedContent", body);
        JsonNode embedding = response.path("embedding");
        JsonNode values = embedding.path("values");
        if (values.size() != 768) {
            throw new RestClientException("Gemini sent " + values.size() + " numbers, not 768");
        }

        return objectMapper.treeToValue(values, float[].class);
    }

    public String generate(String prompt) {
        Map<String, Object> body = Map.of("contents", List.of(content(prompt)));

        JsonNode response = post(answerModel + ":generateContent", body);
        JsonNode candidates = response.path("candidates");
        JsonNode firstCandidate = candidates.path(0);
        JsonNode content = firstCandidate.path("content");
        JsonNode parts = content.path("parts");

        // Gemini can send one answer in several parts
        StringBuilder answer = new StringBuilder();
        for (JsonNode part : parts) {
            answer.append(part.path("text").asString());
        }
        String text = answer.toString().strip();
        if (text.isEmpty()) {
            log.warn("Gemini sent no answer: {}", response);
        }
        return text;
    }

    private JsonNode post(String path, Map<String, Object> body) {
        JsonNode response = restClient.post().uri("/" + path).body(body).retrieve().body(JsonNode.class);
        if (response == null) {
            throw new RestClientException("Gemini sent an empty reply");
        }
        return response;
    }

    private Map<String, Object> content(String text) {
        return Map.of("parts", List.of(Map.of("text", text)));
    }
}
