package com.docsassistant.doc;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Repository
public class ChunkRepository {

    private final JdbcClient jdbcClient;

    public ChunkRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<Chunk> findByPath(String project, String path) {
        return jdbcClient.sql("SELECT path, heading, text FROM chunks WHERE project = ? AND path = ?")
                .params(project, path)
                .query(Chunk.class)
                .list();
    }

    // <=> is the distance between two vectors
    public List<Chunk> findClosest(String project, float[] embedding) {
        return jdbcClient.sql("SELECT path, heading, text FROM chunks WHERE project = ? ORDER BY embedding <=> ?::vector LIMIT 4")
                .params(project, Arrays.toString(embedding))
                .query(Chunk.class)
                .list();
    }

    public void save(String project, Chunk chunk, float[] embedding) {
        jdbcClient.sql("INSERT INTO chunks (project, path, heading, text, embedding) VALUES (?, ?, ?, ?, ?::vector)")
                .params(project, chunk.path(), chunk.heading(), chunk.text(), Arrays.toString(embedding))
                .update();
    }

    public void delete(String project, Chunk chunk) {
        jdbcClient.sql("DELETE FROM chunks WHERE project = ? AND path = ? AND heading = ? AND text = ?")
                .params(project, chunk.path(), chunk.heading(), chunk.text())
                .update();
    }

    // files taken off the list or moved to another project
    public void deleteUnlisted(Map<String, List<String>> projects) {
        List<Object[]> listed = projects.entrySet().stream()
                .flatMap(project -> project.getValue().stream().map(path -> new Object[]{project.getKey(), path}))
                .toList();
        jdbcClient.sql("DELETE FROM chunks WHERE (project, path) NOT IN (:listed)")
                .param("listed", listed)
                .update();
    }
}
