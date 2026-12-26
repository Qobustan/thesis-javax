-- Fix upload_date column type from VARCHAR(50) to TIMESTAMP
-- The VARCHAR(50) type caused ConversionFailedException when Spring Data JDBC
-- tried to map the PostgreSQL timestamp string format to java.time.LocalDateTime

ALTER TABLE professor_profile_files
    ALTER COLUMN upload_date TYPE TIMESTAMP USING upload_date::TIMESTAMP;

ALTER TABLE professor_topics_files
    ALTER COLUMN upload_date TYPE TIMESTAMP USING upload_date::TIMESTAMP;
