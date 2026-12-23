package com.docsassistant.doc;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;

@Repository
public class ChunkRepository {

    private final JdbcClient jdbcClient;

    public ChunkRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<Chunk> findByPath(String path) {
        return jdbcClient.sql("SELECT path, heading, text FROM chunks WHERE path = ?")
                .param(path)
                .query(Chunk.class)
                .list();
    }

    // <=> is the distance between two vectors, so the closest meaning comes first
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

    public void delete(Chunk chunk) {
        jdbcClient.sql("DELETE FROM chunks WHERE path = ? AND heading = ? AND text = ?")
                .params(chunk.path(), chunk.heading(), chunk.text())
                .update();
    }
}
