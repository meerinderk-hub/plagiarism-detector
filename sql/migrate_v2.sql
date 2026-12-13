-- Run once on an EXISTING database, before deploying the updated WAR.
USE plagiarism_db;
ALTER TABLE comparison_reports ADD COLUMN cosine_similarity DECIMAL(5,2) NOT NULL DEFAULT 0 AFTER similarity;
-- Existing reports have 0 as the placeholder; recompare documents for real TF-IDF scores.
