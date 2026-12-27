# docs-assistant

Spring Boot RAG service that answers questions about my projects, [payments-platform](https://github.com/xYuvrajx/payments-platform) and [feature-flags](https://github.com/xYuvrajx/feature-flags), from their docs.

RAG means it first searches the docs for the parts closest to the question, and then asks Gemini to answer from only those parts.

## How it works

When the app starts:

1. It downloads the docs listed in `application.yaml` from GitHub.
2. It splits them into small chunks: a paragraph, a list item, a table or a code block.
3. Gemini turns each new chunk into an embedding, a list of 768 numbers that stands for its meaning.
4. The text and its embedding are saved in PostgreSQL with pgvector. Chunks that haven't changed are skipped.

When someone asks a question:

1. Gemini turns the question into an embedding too.
2. PostgreSQL finds the 4 closest chunks.
3. Gemini gets the question, a short description of the project and those 4 chunks, and writes the answer. Small talk gets a short reply, and questions about anything else a polite no.

## Run it

You need Java 25, Docker and a free [Gemini API key](https://aistudio.google.com/apikey).

1. Copy `.env.example` to `.env.local`. Fill in `GEMINI_API_KEY`, and set `API_KEY` to any long random text.
2. Start the database and the app:

   ```sh
   docker compose --env-file .env.local up -d
   ./mvnw spring-boot:run
   ```

The first start takes a few minutes, because the free Gemini plan allows 100 embeddings a minute.

## Ask a question

```sh
curl http://localhost:8093/ask \
  -H "X-Api-Key: your-api-key" \
  -H "Content-Type: application/json" \
  -d '{"project": "payments", "question": "What fee does the platform take?"}'
```

```json
{"answer": "The platform takes a 2% fee on each payment, including refunded ones."}
```

`project` is `payments` or `feature-flags`.

## Refresh the docs

After pushing changes to GitHub, run this to update the index without restarting the app.

```sh
curl -i -X POST http://localhost:8093/reindex \
  -H "X-Api-Key: your-api-key"
```

The request waits while the app checks all configured files, embeds new or changed chunks and removes outdated chunks from those files. Unchanged chunks keep their embeddings.

The endpoint returns `204` on success, `401` for a missing or incorrect key, or `503` if GitHub or Gemini fails. You can retry a partial update.

## Code

| Folder | What's in it |
|---|---|
| `ask` | The `/ask` endpoint: finds the closest chunks and gets the answer |
| `doc` | Downloads, splits, saves and searches the docs |
| `gemini` | Calls to Gemini for embeddings and answers |
| `config` | Extra settings the native build needs |

## Built with

Java 25, Spring Boot, PostgreSQL with pgvector, Flyway and Gemini.

Every code change pushed to `main` is built into a native Linux binary with GraalVM on GitHub Actions, and installed on my VM.
