CREATE INDEX idx_review_media  ON Review  USING BTREE (mediaID);
CREATE INDEX idx_ingenre_genre ON InGenre USING BTREE (genreID);

ANALYZE;


