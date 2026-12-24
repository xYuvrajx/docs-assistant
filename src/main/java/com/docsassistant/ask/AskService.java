package com.docsassistant.ask;

import com.docsassistant.doc.Chunk;
import com.docsassistant.doc.ChunkRepository;
import com.docsassistant.gemini.GeminiClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AskService {

    private final GeminiClient geminiClient;
    private final ChunkRepository chunkRepository;

    public AskService(GeminiClient geminiClient, ChunkRepository chunkRepository) {
        this.geminiClient = geminiClient;
        this.chunkRepository = chunkRepository;
    }

    public String ask(String project, String question) {
        float[] embedding = geminiClient.embed("task: question answering | query: " + question);
        List<Chunk> chunks = chunkRepository.findClosest(project, embedding);

        StringBuilder docs = new StringBuilder();
        for (Chunk chunk : chunks) {
            docs.append(chunk.heading()).append('\n').append(chunk.text()).append("\n\n");
        }

        String prompt = """
                Answer the question using only these docs, in at most three sentences of plain text.
                If the docs have nothing to do with the question, reply "I couldn't find that in the docs."

                Docs:
                %s
                Question: %s
                """.formatted(docs, question);
        String answer = geminiClient.generate(prompt);
        // Gemini sends no text when it blocks a prompt
        if (answer.isEmpty()) {
            return "I can't answer that one.";
        }
        return answer;
    }
}
