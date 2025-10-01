-- Create chat_messages table
CREATE TABLE chat_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id UUID NOT NULL,
    sender VARCHAR(20) NOT NULL CHECK (sender IN ('USER', 'ASSISTANT')),
    content TEXT NOT NULL,
    retrieved_context JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign key with cascade delete
    CONSTRAINT fk_chat_messages_session
        FOREIGN KEY (session_id)
        REFERENCES chat_sessions(id)
        ON DELETE CASCADE
);

-- Create indexes for chat_messages
CREATE INDEX idx_chat_messages_session_id ON chat_messages(session_id);
CREATE INDEX idx_chat_messages_session_created ON chat_messages(session_id, created_at ASC);
CREATE INDEX idx_chat_messages_created_at ON chat_messages(created_at DESC);

-- GIN index for JSONB context queries (for future full-text search)
CREATE INDEX idx_chat_messages_context_gin ON chat_messages USING GIN(retrieved_context);

-- Add comments for documentation
COMMENT ON TABLE chat_messages IS 'Stores chat messages within sessions';
COMMENT ON COLUMN chat_messages.id IS 'Unique message identifier (UUID)';
COMMENT ON COLUMN chat_messages.session_id IS 'Reference to chat session';
COMMENT ON COLUMN chat_messages.sender IS 'Message sender (USER or ASSISTANT)';
COMMENT ON COLUMN chat_messages.content IS 'Message text content (unlimited length)';
COMMENT ON COLUMN chat_messages.retrieved_context IS 'RAG context in JSONB format (nullable, max 10MB)';
COMMENT ON COLUMN chat_messages.created_at IS 'Message creation timestamp';

