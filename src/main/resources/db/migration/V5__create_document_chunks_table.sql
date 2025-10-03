-- Create document_chunks table for storing chunked text with vector embeddings

CREATE TABLE document_chunks (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_id     UUID NOT NULL,
    chunk_text      TEXT NOT NULL,
    chunk_index     INTEGER NOT NULL,
    start_char      INTEGER,
    end_char        INTEGER,
    token_count     INTEGER,
    embedding       vector(384),
    metadata        JSONB,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_document_chunks_document
        FOREIGN KEY (document_id)
        REFERENCES documents(id)
        ON DELETE CASCADE,
    
    CONSTRAINT chk_chunk_text_not_empty CHECK (LENGTH(TRIM(chunk_text)) > 0),
    CONSTRAINT chk_chunk_index_non_negative CHECK (chunk_index >= 0),
    CONSTRAINT chk_start_char_non_negative CHECK (start_char IS NULL OR start_char >= 0),
    CONSTRAINT chk_end_char_positive CHECK (end_char IS NULL OR end_char > 0),
    CONSTRAINT chk_token_count_positive CHECK (token_count IS NULL OR token_count > 0),
    CONSTRAINT chk_char_positions CHECK (start_char IS NULL OR end_char IS NULL OR end_char > start_char)
);

-- Standard indexes
CREATE INDEX idx_document_chunks_document_id ON document_chunks(document_id);
CREATE INDEX idx_document_chunks_chunk_index ON document_chunks(document_id, chunk_index);
CREATE INDEX idx_document_chunks_created_at ON document_chunks(created_at DESC);

-- GIN index for JSONB metadata
CREATE INDEX idx_document_chunks_metadata ON document_chunks USING gin(metadata) WHERE metadata IS NOT NULL;

-- Vector similarity indexes
-- IVFFlat index for fast approximate search (good for large datasets)
CREATE INDEX idx_document_chunks_embedding_ivfflat ON document_chunks
USING ivfflat (embedding vector_cosine_ops)
WITH (lists = 100);

-- HNSW index for accurate search (slower build, faster query)
-- Uncomment if you need more accurate search at the cost of slower inserts
-- CREATE INDEX idx_document_chunks_embedding_hnsw ON document_chunks
-- USING hnsw (embedding vector_cosine_ops)
-- WITH (m = 16, ef_construction = 64);

-- Add unique constraint for document_id + chunk_index
CREATE UNIQUE INDEX idx_document_chunks_unique_position ON document_chunks(document_id, chunk_index);

-- Add table comments
COMMENT ON TABLE document_chunks IS 'Stores document chunks with vector embeddings for similarity search';
COMMENT ON COLUMN document_chunks.id IS 'Unique identifier for the chunk';
COMMENT ON COLUMN document_chunks.document_id IS 'Foreign key to documents table';
COMMENT ON COLUMN document_chunks.chunk_text IS 'The text content of this chunk';
COMMENT ON COLUMN document_chunks.chunk_index IS 'Sequential index of chunk within document (0-based)';
COMMENT ON COLUMN document_chunks.start_char IS 'Starting character position in original document';
COMMENT ON COLUMN document_chunks.end_char IS 'Ending character position in original document';
COMMENT ON COLUMN document_chunks.token_count IS 'Approximate number of tokens in chunk';
COMMENT ON COLUMN document_chunks.embedding IS '384-dimensional vector embedding from sentence-transformers/all-MiniLM-L6-v2';
COMMENT ON COLUMN document_chunks.metadata IS 'Additional chunk metadata (e.g., section, heading)';

