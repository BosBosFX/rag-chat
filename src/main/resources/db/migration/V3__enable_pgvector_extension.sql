-- Enable pgvector extension for vector similarity search
-- This extension allows storing and querying vector embeddings in PostgreSQL

CREATE EXTENSION IF NOT EXISTS vector;

-- Verify extension is installed
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_extension WHERE extname = 'vector'
    ) THEN
        RAISE EXCEPTION 'pgvector extension installation failed';
    END IF;
END $$;

-- Add comment for documentation
COMMENT ON EXTENSION vector IS 'Vector similarity search for PostgreSQL - used for RAG embeddings';

