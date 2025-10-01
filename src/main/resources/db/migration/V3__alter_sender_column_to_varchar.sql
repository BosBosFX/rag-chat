-- Drop the custom enum type constraint and convert sender column to VARCHAR
-- This provides better compatibility with Hibernate/JPA

-- First, alter the column type to VARCHAR
ALTER TABLE chat_messages ALTER COLUMN sender TYPE VARCHAR(20);

-- Add a CHECK constraint to ensure only valid values
ALTER TABLE chat_messages ADD CONSTRAINT check_sender_value 
    CHECK (sender IN ('USER', 'ASSISTANT'));

-- Drop the old enum type if it exists
DROP TYPE IF EXISTS message_sender CASCADE;

-- Update comment
COMMENT ON COLUMN chat_messages.sender IS 'Message sender (USER or ASSISTANT) - VARCHAR with CHECK constraint';

