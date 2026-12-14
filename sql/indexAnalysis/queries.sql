

-- average rating of one work (work details from project)
SELECT AVG(rating) 
FROM Review 
WHERE mediaID = 5000;



-- count the works in one genre (like genre filter or Discover New Works)
SELECT COUNT(*) 
FROM InGenre 
WHERE genreID = 3;
