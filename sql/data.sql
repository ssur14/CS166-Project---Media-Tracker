INSERT INTO appUser (username, email, password, joinDate, role) VALUES
('alex_rivera', 'alex.rivera@example.com', 'hash_pw_991a', '2023-01-15', 'admin'),
('sarah_chen', 'schen88@example.com', 'hash_pw_482b', '2023-03-22', 'user'),
('marcus_vance', 'mvance@example.com', 'hash_pw_773c', '2023-05-10', 'user'),
('elena_rostova', 'elena.r@example.com', 'hash_pw_104d', '2023-07-04', 'user'),
('devon_brooks', 'dbrooks99@example.com', 'hash_pw_665e', '2023-09-18', 'admin'),
('priya_patel', 'priya.patel@example.com', 'hash_pw_336f', '2024-01-09', 'user'),
('liam_oconnor', 'loconnor@example.com', 'hash_pw_827g', '2024-02-28', 'user'),
('hana_sato', 'hana.sato@example.com', 'hash_pw_518h', '2024-04-12', 'user'),
('tyler_k', 'tk_reads@example.com', 'hash_pw_209i', '2024-06-30', 'user'),
('chloe_dubois', 'cdubois@example.com', 'hash_pw_940j', '2024-08-14', 'user');

INSERT INTO Genre (name) VALUES
('Fantasy'),
('Sci-Fi'),
('Mystery'),
('Romance'),
('Action'),
('Slice of Life'),
('Horror'),
('Psychological'),
('Historical'),
('Cyberpunk');

INSERT INTO Media (title, type, releaseYear, releaseStatus, totalUnits, description, sourceMediaID) VALUES
('Clockwork Horizon', 'novel', 2018, 'completed', 6, 'A detective investigates time anomalies in a steampunk capital.', NULL),
('Starfall Syndicate', 'comic', 2020, 'ongoing', 45, 'Smugglers on the outer rim uncover an ancient galactic weapon.', NULL),
('Whispering Pines', 'novel', 2015, 'completed', 1, 'A psychological thriller set in an isolated mountain town.', NULL),
('Neon Ronin', 'comic', 2021, 'ongoing', 32, 'A cybernetically enhanced samurai seeks vengeance in Neo-Kyoto.', NULL),
('Baker Street Ghosts', 'novel', 2019, 'completed', 3, 'Victorian mediums solve paranormal crimes in London.', NULL),
('Clockwork Horizon: The Animation', 'anime', 2021, 'completed', 24, 'Anime adaptation of the Clockwork Horizon light novel series.', 1),
('Starfall Syndicate: Zero', 'anime', 2023, 'ongoing', 12, 'Animated series adapting the first two arcs of the comic.', 2),
('Whispering Pines (Graphic Novel)', 'comic', 2019, 'completed', 4, 'Illustrated comic adaptation of the best-selling horror novel.', 3),
('Neon Ronin: Overdrive', 'anime', 2024, 'ongoing', 10, 'High-octane anime adaptation of the Neon Ronin comic.', 4),
('Baker Street Ghosts: Crimson Case', 'anime', 2022, 'completed', 13, 'Animated adaptation covering the first novel in the trilogy.', 5);

INSERT INTO mediaList (name, description, createdDate, isPublic, userID) VALUES
('Weekend Binge', 'Completed anime series I can finish over a weekend.', '2023-02-01', TRUE, 1),
('Cyberpunk Essentials', 'Must-read and must-watch futuristic stories.', '2023-04-15', TRUE, 2),
('Private Backlog', 'Things I plan to read next year.', '2023-06-20', FALSE, 2),
('Top Mystery Picks', 'Best detective and supernatural mysteries.', '2023-08-11', TRUE, 3),
('Adaptation Comparisons', 'Source novels paired with their anime counterparts.', '2023-10-05', TRUE, 4),
('Admin Featured', 'Curated list for the front page showcase.', '2024-01-20', TRUE, 5),
('Late Night Scares', 'Horror and psychological thrillers.', '2024-03-02', FALSE, 6),
('Ongoing Hype', 'Series I am currently following week-to-week.', '2024-05-19', TRUE, 7),
('Quick Reads', 'Short novels and standalone graphic novels.', '2024-07-08', TRUE, 8),
('Favorites of All Time', 'My personal 10/10 hall of fame.', '2024-09-01', FALSE, 10);

INSERT INTO Review (userID, mediaID, rating, reviewText, reviewdate) VALUES
(1, 1, 9, 'Fantastic world-building and a tightly woven mystery.', '2023-02-10'),
(2, 4, 8, 'Incredible art style, though the pacing slows down in volume 3.', '2023-04-20'),
(3, 5, 7, 'Fun characters, great rainy-day read.', '2023-06-01'),
(4, 6, 10, 'One of the most faithful and gorgeous adaptations I have ever seen.', '2023-08-15'),
(5, 2, 8, 'Great sci-fi action with a very likable crew.', '2023-10-12'),
(6, 3, 9, 'Genuinely unsettling atmosphere from start to finish.', '2024-02-05'),
(7, 7, 6, 'Animation is solid, but it skips too much character development.', '2024-03-18'),
(8, 8, 8, NULL, '2024-05-22'),
(9, 9, 9, 'The fight choreography in episode 4 alone makes this worth watching.', '2024-07-14'),
(10, 10, 5, NULL, '2024-09-05'),
(4, 1, 9, 'Loved the ending.', '2024-10-08'),
(5, 1, 7, NULL, '2024-10-09');


-- 1. Tracks (20 rows, unique (userID, mediaID) pairs, progress aligned with Media.totalUnits)
INSERT INTO Tracks (userID, mediaID, status, currentProgress, lastUpdated) VALUES
(1, 1, 'Completed', 6, '2023-02-10'),
(1, 6, 'Completed', 24, '2023-03-01'),
(1, 2, 'In Progress', 30, '2024-08-15'),
(2, 4, 'Completed', 32, '2023-04-20'),
(2, 9, 'In Progress', 8, '2024-09-02'),
(2, 3, 'Plan to Start', 0, '2024-07-11'),
(3, 5, 'Completed', 3, '2023-06-01'),
(3, 10, 'Completed', 13, '2023-06-18'),
(3, 1, 'In Progress', 4, '2024-05-09'),
(4, 6, 'Completed', 24, '2023-08-15'),
(4, 1, 'Completed', 6, '2023-09-04'),
(5, 2, 'In Progress', 40, '2024-09-10'),
(5, 7, 'Dropped', 5, '2023-11-22'),
(6, 3, 'Completed', 1, '2024-02-05'),
(6, 8, 'Completed', 4, '2024-02-19'),
(7, 7, 'Completed', 12, '2024-03-18'),
(7, 4, 'In Progress', 18, '2024-08-29'),
(8, 8, 'Completed', 4, '2024-05-22'),
(9, 9, 'In Progress', 9, '2024-07-14'),
(10, 10, 'Dropped', 4, '2024-09-05');

-- 2. Contains (20 rows, unique (listID, mediaID) pairs matching list themes)
INSERT INTO Contains (listID, mediaID) VALUES
(1, 6),
(1, 10),
(2, 2),
(2, 4),
(2, 7),
(2, 9),
(3, 1),
(3, 3),
(4, 1),
(4, 5),
(4, 6),
(5, 1),
(5, 6),
(5, 3),
(5, 8),
(6, 4),
(6, 9),
(7, 3),
(7, 8),
(8, 2);

-- 3. InGenre (20 rows, unique (mediaID, genreID) pairs: 1=Fantasy, 2=Sci-Fi, 3=Mystery, 4=Romance, 5=Action, 6=Slice of Life, 7=Horror, 8=Psychological, 9=Historical, 10=Cyberpunk)
INSERT INTO InGenre (mediaID, genreID) VALUES
(1, 3),
(1, 2),
(2, 2),
(2, 5),
(3, 7),
(3, 8),
(4, 10),
(4, 5),
(5, 3),
(5, 9),
(6, 3),
(6, 2),
(7, 2),
(7, 5),
(8, 7),
(8, 8),
(9, 10),
(9, 5),
(10, 3),
(10, 9);

-- 4. Follows (20 rows, unique (userID, listID) pairs)
INSERT INTO Follows (userID, listID) VALUES
(1, 2),
(1, 4),
(2, 1),
(2, 6),
(3, 1),
(3, 5),
(4, 2),
(4, 6),
(5, 4),
(5, 8),
(6, 1),
(6, 4),
(7, 2),
(7, 6),
(8, 1),
(8, 5),
(9, 2),
(9, 8),
(10, 4),
(10, 9);






-- joins + GROUP BY / HAVING + boundary testing

-- second and third reviews for works 1 and 4 (boundary ratings 1 and 10, NULL review text)
INSERT INTO Review (userID, mediaID, rating, reviewText, reviewdate) VALUES
(2, 1, 10, 'Masterpiece steampunk detective story.', '2024-10-01'),
(3, 1, 8, NULL, '2024-10-05'),
(5, 4, 1, 'Could not get into the pacing at all.', '2024-10-12');

-- unreviewed, untracked work with 0 totalUnits (tests the totalUnits = 0 boundary and LEFT JOIN  IS NULL)
INSERT INTO Media (title, type, releaseYear, releaseStatus, totalUnits, description, sourceMediaID) VALUES
('Untitled Upcoming Project', 'anime', 2026, 'ongoing', 0, 'Announced series with 0 episodes released yet.', NULL);

INSERT INTO InGenre (mediaID, genreID)
SELECT mediaID, 2 FROM Media WHERE title = 'Untitled Upcoming Project';




