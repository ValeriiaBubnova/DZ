ALTER TABLE booking
    ADD COLUMN IF NOT EXISTS email TEXT NOT NULL DEFAULT 'test@example.com';