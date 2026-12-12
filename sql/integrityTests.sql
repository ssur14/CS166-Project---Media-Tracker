
-- ==========================================
-- 1. PRIMARY KEY VIOLATIONS (Duplicate keys)
-- ==========================================

-- Fails Tracks PK: (1, 1) already exists
INSERT INTO Tracks (userID, mediaID, status, currentProgress)
VALUES (1, 1, 'In Progress', 2);

-- Fails Contains PK: (1, 6) already exists
INSERT INTO Contains (listID, mediaID)
VALUES (1, 6);

-- Fails InGenre PK: (1, 3) already exists
INSERT INTO InGenre (mediaID, genreID)
VALUES (1, 3);

-- Fails Follows PK: (1, 2) already exists
INSERT INTO Follows (userID, listID)
VALUES (1, 2);

-- Fails Review PK: (1, 1) already exists
INSERT INTO Review (userID, mediaID, rating, reviewText, reviewdate)
VALUES (1, 1, 5, 'Second review by the same user', '2026-11-19');

-- ==========================================
-- 2. UNIQUE / CANDIDATE KEY VIOLATIONS
-- ==========================================

-- Fails appUser UNIQUE(username): 'alex_rivera' is already taken
INSERT INTO appUser (username, email, password, joinDate, role)
VALUES ('alex_rivera', 'new.alex@example.com', 'hash_pw_000x', '2026-11-19', 'user');

-- Fails appUser UNIQUE(email): 'schen88@example.com' is already taken
INSERT INTO appUser (username, email, password, joinDate, role)
VALUES ('sarah_new', 'schen88@example.com', 'hash_pw_000y', '2026-11-19', 'user');

-- Fails Genre UNIQUE(name): 'Cyberpunk' already exists
INSERT INTO Genre (name)
VALUES ('Cyberpunk');

-- ==========================================
-- 3. FOREIGN KEY VIOLATIONS (Missing parent IDs)
-- ==========================================

-- Fails mediaList FK(userID): userID 999 does not exist in appUser
INSERT INTO mediaList (name, description, createdDate, isPublic, userID)
VALUES ('Ghost List', 'Orphaned user reference', '2026-11-19', TRUE, 999);

-- Fails Media self-referencing FK(sourceMediaID): mediaID 999 does not exist
INSERT INTO Media (title, type, releaseYear, releaseStatus, totalUnits, description, sourceMediaID)
VALUES ('Orphan Adaptation', 'anime', 2026, 'ongoing', 12, 'Points to nonexistent source', 999);

-- Fails Review FK(mediaID): mediaID 999 does not exist
INSERT INTO Review (userID, mediaID, rating, reviewText, reviewdate)
VALUES (1, 999, 8, 'Reviewing a nonexistent show', '2026-11-19');

-- Fails Tracks FK(userID): userID 999 does not exist
INSERT INTO Tracks (userID, mediaID, status, currentProgress)
VALUES (999, 1, 'Plan to Start', 0);

-- Fails Contains FK(listID): listID 999 does not exist
INSERT INTO Contains (listID, mediaID)
VALUES (999, 1);

-- Fails InGenre FK(genreID): genreID 999 does not exist
INSERT INTO InGenre (mediaID, genreID)
VALUES (1, 999);

-- Fails Follows FK(listID): listID 999 does not exist
INSERT INTO Follows (userID, listID)
VALUES (1, 999);

-- ==========================================
-- 4. CHECK AND NOT NULL VIOLATIONS
-- ==========================================

-- Fails CHECK (rating BETWEEN 1 AND 10): rating = 11
INSERT INTO Review (userID, mediaID, rating, reviewText, reviewdate)
VALUES (1, 2, 11, 'Out of range high', '2026-11-19');

-- Fails CHECK (rating BETWEEN 1 AND 10): rating = 0
INSERT INTO Review (userID, mediaID, rating, reviewText, reviewdate)
VALUES (1, 3, 0, 'Out of range low', '2026-11-19');

-- Fails CHECK (status IN (...)): invalid status string
-- (progress is 0 so trgTouchTracks does not rewrite the status to 'Completed')
INSERT INTO Tracks (userID, mediaID, status, currentProgress)
VALUES (1, 3, 'Rewatching', 0);

-- Fails CHECK (currentProgress >= 0): negative progress
INSERT INTO Tracks (userID, mediaID, status, currentProgress)
VALUES (1, 4, 'In Progress', -5);

-- Fails CHECK (type IN ('anime', 'novel', 'comic')): invalid media type
INSERT INTO Media (title, type, releaseYear, releaseStatus, totalUnits)
VALUES ('Invalid Format Movie', 'movie', 2025, 'completed', 1);

-- Fails CHECK (totalUnits >= 0): negative unit count
INSERT INTO Media (title, type, releaseYear, releaseStatus, totalUnits)
VALUES ('Negative Episodes', 'anime', 2025, 'ongoing', -1);

-- Fails CHECK (sourceMediaID <> mediaID): a work cannot be its own source
UPDATE Media SET sourceMediaID = mediaID WHERE mediaID = 1;

-- Fails NOT NULL constraint on appUser.password
INSERT INTO appUser (username, email, password, joinDate, role)
VALUES ('null_pw_user', 'nullpw@example.com', NULL, '2026-11-19', 'user');

-- ==========================================
-- 5. TRIGGER VIOLATIONS (Business rules)
-- ==========================================

-- Fails trgProgress: progress 50 exceeds totalUnits 3 of mediaID 5
INSERT INTO Tracks (userID, mediaID, status, currentProgress)
VALUES (2, 5, 'In Progress', 50);

-- Fails trgProgress (UPDATE): progress 99 exceeds totalUnits 45 of mediaID 2
UPDATE Tracks SET currentProgress = 99 WHERE userID = 1 AND mediaID = 2;

-- Fails trgUnits: userID 1 already has progress 6 on mediaID 1
UPDATE Media SET totalUnits = 2 WHERE mediaID = 1;

-- Fails trgFollow: userID 1 owns listID 1 and cannot follow it
INSERT INTO Follows (userID, listID)
VALUES (1, 1);

-- Fails trgFollow: listID 3 is private
INSERT INTO Follows (userID, listID)
VALUES (4, 3);

-- ==========================================
-- 6. TRIGGER THAT SUCCEEDS (trgTouchTracks, rolled back afterwards)
-- ==========================================

-- Succeeds: progress reaches totalUnits 45, so status becomes 'Completed' and lastUpdated is refreshed
BEGIN;
UPDATE Tracks SET currentProgress = 45 WHERE userID = 1 AND mediaID = 2;
SELECT userID, mediaID, status, currentProgress, lastUpdated FROM Tracks WHERE userID = 1 AND mediaID = 2;
ROLLBACK;
