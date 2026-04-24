-- V1__init.sql
-- Initial database setup for Customer Support Brain

-- Create account_tones table
CREATE TABLE IF NOT EXISTS account_tones (
    account_id UUID PRIMARY KEY,
    tone_prompt TEXT,
    company_name VARCHAR(255)
);
