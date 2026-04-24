-- V3__pgvector_indexes.sql
-- Vector similarity indexes for pgvector

-- Create IVFFlat index for cosine similarity search
CREATE INDEX IF NOT EXISTS idx_chunks_embedding_ivfflat
ON knowledge_chunks
USING ivfflat (embedding vector_cosine_ops)
WITH (lists = 100);

-- Alternative: Use HNSW index for better performance with large datasets
-- CREATE INDEX IF NOT EXISTS idx_chunks_embedding_hnsw
-- ON knowledge_chunks
-- USING hnsw (embedding vector_cosine_ops)
-- WITH (m = 16, ef_construction = 64);
