-- Create documents table for storing knowledge base documents

CREATE TABLE documents (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title           VARCHAR(500) NOT NULL,
    content         TEXT NOT NULL,
    source          VARCHAR(255),
    file_name       VARCHAR(255),
    file_type       VARCHAR(50),
    file_size       BIGINT,
    metadata        JSONB,
    user_id         VARCHAR(255),
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by      VARCHAR(255),
    
    CONSTRAINT chk_title_not_empty CHECK (LENGTH(TRIM(title)) > 0),
    CONSTRAINT chk_content_not_empty CHECK (LENGTH(TRIM(content)) > 0),
    CONSTRAINT chk_file_size_positive CHECK (file_size IS NULL OR file_size > 0)
);

-- Create indexes for performance
CREATE INDEX idx_documents_user_id ON documents(user_id) WHERE user_id IS NOT NULL;
CREATE INDEX idx_documents_is_active ON documents(is_active);
CREATE INDEX idx_documents_created_at ON documents(created_at DESC);
CREATE INDEX idx_documents_source ON documents(source) WHERE source IS NOT NULL;

-- GIN index for JSONB metadata queries
CREATE INDEX idx_documents_metadata ON documents USING gin(metadata) WHERE metadata IS NOT NULL;

-- Index for title search
CREATE INDEX idx_documents_title_search ON documents USING gin(to_tsvector('english', title));

-- Function to automatically update updated_at timestamp
CREATE OR REPLACE FUNCTION update_documents_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger to update updated_at on row update
CREATE TRIGGER trigger_update_documents_updated_at
    BEFORE UPDATE ON documents
    FOR EACH ROW
    EXECUTE FUNCTION update_documents_updated_at();

-- Add table comment
COMMENT ON TABLE documents IS 'Stores documents in the knowledge base for RAG system';
COMMENT ON COLUMN documents.id IS 'Unique identifier for the document';
COMMENT ON COLUMN documents.title IS 'Document title or heading';
COMMENT ON COLUMN documents.content IS 'Full text content of the document';
COMMENT ON COLUMN documents.source IS 'Source of the document (e.g., uploaded, api, seeded)';
COMMENT ON COLUMN documents.metadata IS 'Flexible JSONB field for additional document metadata';
COMMENT ON COLUMN documents.is_active IS 'Soft delete flag - false means document is deleted';

