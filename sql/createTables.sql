
DROP TABLE IF EXISTS Follows CASCADE;
DROP TABLE IF EXISTS Contains CASCADE;
DROP TABLE IF EXISTS InGenre CASCADE;
DROP TABLE IF EXISTS Tracks CASCADE;
DROP TABLE IF EXISTS Review CASCADE;
DROP TABLE IF EXISTS mediaList CASCADE;
DROP TABLE IF EXISTS Genre CASCADE;
DROP TABLE IF EXISTS Media CASCADE;
DROP TABLE IF EXISTS appUser CASCADE;



CREATE TABLE appUser (
    userID     INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, -- database needs to make its own ids (especially for lists and such)
    username   VARCHAR(50)  NOT NULL        UNIQUE,
    email      VARCHAR(100) NOT NULL        UNIQUE,
    password   VARCHAR(100) NOT NULL,           
    joinDate   DATE         NOT NULL        DEFAULT CURRENT_DATE,
    
    role       VARCHAR(10)  NOT NULL        DEFAULT 'user',
    
    CHECK (role IN ('user', 'admin'))
);

CREATE TABLE Media (
    mediaID       INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title         TEXT      NOT NULL,
    type          TEXT      NOT NULL,
    releaseYear   INT,
    releaseStatus TEXT      NOT NULL,
    totalUnits    INT,                              -- NULL allowed for ongoing works
    description   TEXT,
    sourceMediaID INT,
    
    CHECK (type IN ('anime', 'novel', 'comic')),
    CHECK (releaseStatus IN ('ongoing', 'completed')),
    CHECK (totalUnits IS NULL OR totalUnits >= 0),
    CHECK (sourceMediaID IS NULL OR sourceMediaID <> mediaID),

    FOREIGN KEY (sourceMediaID) REFERENCES Media(mediaID) ON DELETE SET NULL
);

CREATE TABLE Genre (
    genreID INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name    TEXT            NOT NULL        UNIQUE
);

CREATE TABLE mediaList (
    listID      INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        TEXT        NOT NULL,
    description TEXT,
    createdDate DATE                        DEFAULT CURRENT_DATE,
    isPublic    BOOLEAN     NOT NULL        DEFAULT FALSE,
    userID      INT         NOT NULL,

    FOREIGN KEY (userID) REFERENCES appUser(userID) ON DELETE CASCADE
);

CREATE TABLE Review (
    userID      INT         NOT NULL,
    mediaID     INT         NOT NULL,
    rating      INT         NOT NULL,
    reviewText  TEXT,                                -- may be NULL
    reviewDate DATE         NOT NULL        DEFAULT CURRENT_DATE,
    
    PRIMARY KEY (userID, mediaID),
    CHECK (rating BETWEEN 1 AND 10),

    FOREIGN KEY (userID) REFERENCES appUser(userID) ON DELETE CASCADE,
    FOREIGN KEY (mediaID) REFERENCES Media(mediaID)  ON DELETE CASCADE
);

CREATE TABLE Tracks (
    userID          INT     NOT NULL,
    mediaID         INT     NOT NULL,
    status          TEXT    NOT NULL,
    currentProgress INT     NOT NULL        DEFAULT 0,
    lastUpdated     DATE    NOT NULL        DEFAULT CURRENT_DATE,

    PRIMARY KEY (userID, mediaID),

    CHECK (status IN ('Plan to Start', 'In Progress', 'Completed', 'Dropped')),
    CHECK (currentProgress >= 0),

    FOREIGN KEY (userID) REFERENCES appUser(userID) ON DELETE CASCADE,
    FOREIGN KEY (mediaID) REFERENCES Media(mediaID)  ON DELETE CASCADE
);

CREATE TABLE Contains (
    listID          INT     NOT NULL,
    mediaID         INT     NOT NULL,

    PRIMARY KEY (listID, mediaID),

    FOREIGN KEY (listID) REFERENCES mediaList(listID) ON DELETE CASCADE,
    FOREIGN KEY (mediaID) REFERENCES Media(mediaID) ON DELETE CASCADE
);

CREATE TABLE InGenre (
    mediaID         INT     NOT NULL,
    genreID         INT     NOT NULL,

    PRIMARY KEY (mediaID, genreID),

    FOREIGN KEY (mediaID) REFERENCES Media(mediaID) ON DELETE CASCADE,
    FOREIGN KEY (genreID) REFERENCES Genre(genreID) ON DELETE CASCADE
);

CREATE TABLE Follows (
    userID          INT     NOT NULL,
    listID          INT     NOT NULL,

    PRIMARY KEY (userID, listID),

    FOREIGN KEY (userID) REFERENCES appUser(userID) ON DELETE CASCADE,
    FOREIGN KEY (listID) REFERENCES mediaList(listID) ON DELETE CASCADE
);




CREATE INDEX idx_media_title       ON Media(title);           -- search works by name
CREATE INDEX idx_media_type        ON Media(type);            -- filter by format
CREATE INDEX idx_review_media      ON Review(mediaID);        -- avg rating for a work
CREATE INDEX idx_ingenre_genre     ON InGenre(genreID);       -- filter by genre
CREATE INDEX idx_tracks_media      ON Tracks(mediaID);        -- "find new works" and counting trackers
CREATE INDEX idx_medialist_user    ON mediaList(userID);      -- show a user's lists
CREATE INDEX idx_media_source      ON Media(sourceMediaID);   -- find a work's adaptations