package com.docsassistant.doc;

import com.docsassistant.gemini.GeminiClient;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class DocIndexer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DocIndexer.class);

    private final DocsProperties docsProperties;
    private final GitHubClient gitHubClient;
    private final DocSplitter docSplitter;
    private final GeminiClient geminiClient;
    private final ChunkRepository chunkRepository;

    public DocIndexer(DocsProperties docsProperties, GitHubClient gitHubClient, DocSplitter docSplitter,
                      GeminiClient geminiClient, ChunkRepository chunkRepository) {
        this.docsProperties = docsProperties;
        this.gitHubClient = gitHubClient;
        this.docSplitter = docSplitter;
        this.geminiClient = geminiClient;
        this.chunkRepository = chunkRepository;
    }

    @Override
    @NullMarked
    public void run(String... args) {
        reindex();
    }

    // startup and manual requests must not insert the same chunks at once
    public synchronized boolean reindex() {
        boolean success = true;
        for (String project : docsProperties.projects().keySet()) {
            for (String path : docsProperties.projects().get(project)) {
                try {
                    index(project, path);
                } catch (RestClientException e) {
                    success = false;
                    log.warn("Could not update {}: {}", path, e.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("Reindexing interrupted while updating {}", path);
                    return false;
                }
            }
        }
        chunkRepository.deleteUnlisted(docsProperties.projects());
        return success;
    }

    private void index(String project, String path) throws InterruptedException {
        // the same text twice under one heading is one chunk
        List<Chunk> newChunks = docSplitter.split(path, gitHubClient.download(path)).stream().distinct().toList();
        List<Chunk> savedChunks = chunkRepository.findByPath(project, path);
        int added = 0;
        int deleted = 0;

        for (Chunk chunk : newChunks) {
            if (!savedChunks.contains(chunk)) {
                float[] embedding = geminiClient.embed("title: " + chunk.heading() + " | text: " + chunk.text());
                chunkRepository.save(project, chunk, embedding);
                added++;
                // the free tier allows 100 embeddings a minute
                Thread.sleep(600);
            }
        }

        for (Chunk chunk : savedChunks) {
            if (!newChunks.contains(chunk)) {
                chunkRepository.delete(project, chunk);
                deleted++;
            }
        }
        log.info("{}: {} chunks added, {} deleted", path, added, deleted);
    }
}
