


-- average rating of one work (work details screen)
EXPLAIN ANALYZE SELECT AVG(rating) 
FROM Review 
WHERE mediaID = 5000;


-- count the works in one genre (genre filter / Discover New Works)
EXPLAIN ANALYZE SELECT COUNT(*) 
FROM InGenre 
WHERE genreID = 3;

