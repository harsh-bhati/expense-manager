-- Run this if you get "column anomaly does not exist" errors
-- Connect to your expense_manager database and execute:
ALTER TABLE expense ADD COLUMN IF NOT EXISTS anomaly BOOLEAN DEFAULT FALSE;
