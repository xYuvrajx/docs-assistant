CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE chunks (
    id        BIGSERIAL PRIMARY KEY,
    project   VARCHAR(50)  NOT NULL,
    path      VARCHAR(255) NOT NULL,
    heading   TEXT         NOT NULL,
    text      TEXT         NOT NULL,
    embedding VECTOR(768)  NOT NULL
);
