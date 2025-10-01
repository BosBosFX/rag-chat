-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Create chat_sessions table
CREATE TABLE chat_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id VARCHAR(255) NOT NULL,
    session_name VARCHAR(500) NOT NULL,
    is_favorite BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL
);

-- Create indexes for chat_sessions
CREATE INDEX idx_chat_sessions_user_id ON chat_sessions(user_id);
CREATE INDEX idx_chat_sessions_user_deleted ON chat_sessions(user_id, deleted_at);
CREATE INDEX idx_chat_sessions_created_at ON chat_sessions(created_at DESC);

-- Partial index for active sessions only (where deleted_at IS NULL)
CREATE INDEX idx_chat_sessions_active_user ON chat_sessions(user_id, session_name) WHERE deleted_at IS NULL;
CREATE INDEX idx_chat_sessions_favorites ON chat_sessions(user_id, is_favorite) WHERE deleted_at IS NULL AND is_favorite = TRUE;

-- Add comments for documentation
COMMENT ON TABLE chat_sessions IS 'Stores chat sessions for RAG-based chatbot';
COMMENT ON COLUMN chat_sessions.id IS 'Unique session identifier (UUID)';
COMMENT ON COLUMN chat_sessions.user_id IS 'User identifier (string, no FK for microservice isolation)';
COMMENT ON COLUMN chat_sessions.session_name IS 'Session title/name (max 500 chars)';
COMMENT ON COLUMN chat_sessions.is_favorite IS 'Flag indicating if session is marked as favorite';
COMMENT ON COLUMN chat_sessions.created_at IS 'Session creation timestamp';
COMMENT ON COLUMN chat_sessions.updated_at IS 'Last modification timestamp';
COMMENT ON COLUMN chat_sessions.deleted_at IS 'Soft delete timestamp (NULL = active)';

