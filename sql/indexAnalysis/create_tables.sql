-- ==========================================
-- PERFORMANCE DATABASE SETUP & BULK LOAD
-- ==========================================
-- Builds the project schema in the perf database, loads the bulk .dat files,
-- and drops target indexes so initial benchmarks establish a clean baseline.
-- Run from the indexAnalysis folder (reads ../createTables.sql and ../data.sql).

-- 1. Initialize schema and seed data
\i ../createTables.sql
\i ../data.sql

-- 2. Load 200,000 works via a staging table (bypasses GENERATED ALWAYS on mediaID)
DROP TABLE IF EXISTS media_stage;
CREATE TABLE media_stage (
    mediaID int,
    title text,
    type text,
    releaseStatus text,
    totalUnits int,
    sourceMediaID int
);

COPY media_stage
FROM 'media.dat'
WITH DELIMITER ',';

INSERT INTO Media (mediaID, title, type, releaseStatus, totalUnits, sourceMediaID)
OVERRIDING SYSTEM VALUE
SELECT mediaID, title, type, releaseStatus, totalUnits, sourceMediaID
FROM media_stage
ORDER BY mediaID;

DROP TABLE media_stage;

-- Sync the identity sequence to the highest loaded mediaID
SELECT setval(pg_get_serial_sequence('media', 'mediaid'), (SELECT MAX(mediaID) FROM Media));

-- 3. Bulk load 2,000,000 reviews
COPY Review (userID, mediaID, rating)
FROM 'review.dat'
WITH DELIMITER ',';

-- 4. Bulk load 2,000,000 tracking entries
COPY Tracks (userID, mediaID, status, currentProgress)
FROM 'tracks.dat'
WITH DELIMITER ',';

-- 5. Bulk load 200,000 genre links
COPY InGenre (mediaID, genreID)
FROM 'ingenre.dat'
WITH DELIMITER ',';

-- 6. Drop target indexes created by createTables.sql for baseline measurements
DROP INDEX IF EXISTS idx_review_media;
DROP INDEX IF EXISTS idx_tracks_media;
DROP INDEX IF EXISTS idx_media_source;
DROP INDEX IF EXISTS idx_media_title;
DROP INDEX IF EXISTS idx_ingenre_genre;

-- 7. Update visibility maps and planner statistics
VACUUM ANALYZE;