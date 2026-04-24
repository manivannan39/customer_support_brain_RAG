-- V2__knowledge_chunks.sql
-- Knowledge chunks and ticket drafts tables with pgvector support

-- Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Knowledge chunks table for RAG
CREATE TABLE IF NOT EXISTS knowledge_chunks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id UUID NOT NULL,
    chunk_text TEXT NOT NULL,
    embedding vector(1536) NOT NULL,
    source_type VARCHAR(20) NOT NULL,
    source_file TEXT,
    usefulness INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_account_tone FOREIGN KEY (account_id) REFERENCES account_tones(account_id) ON DELETE CASCADE
);

-- Ticket drafts table
CREATE TABLE IF NOT EXISTS ticket_drafts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id UUID NOT NULL,
    ticket_body TEXT NOT NULL,
    draft_text TEXT,
    final_text TEXT,
    confidence VARCHAR(10),
    top_score FLOAT,
    feedback VARCHAR(10),
    tokens_used INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_account FOREIGN KEY (account_id) REFERENCES account_tones(account_id) ON DELETE CASCADE
);

-- Knowledge gaps table
CREATE TABLE IF NOT EXISTS knowledge_gaps (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id UUID NOT NULL,
    ticket_body TEXT,
    top_score FLOAT,
    resolved BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_gap_account FOREIGN KEY (account_id) REFERENCES account_tones(account_id) ON DELETE CASCADE
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_chunks_account ON knowledge_chunks(account_id);
CREATE INDEX IF NOT EXISTS idx_chunks_created ON knowledge_chunks(created_at);
CREATE INDEX IF NOT EXISTS idx_drafts_account ON ticket_drafts(account_id);
CREATE INDEX IF NOT EXISTS idx_drafts_created ON ticket_drafts(created_at);
CREATE INDEX IF NOT EXISTS idx_gaps_account_resolved ON knowledge_gaps(account_id, resolved);
