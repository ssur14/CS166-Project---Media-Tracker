import javax.swing.JTextField;

public class WorkManagementForm extends BaseForm {
    private int userID;

    private JTextField idField = field("Media ID:");
    private JTextField titleField = field("Title:");
    private JTextField typeField = field("Type (anime/novel/comic):");
    private JTextField yearField = field("Year:");
    private JTextField statusField = field("Release (ongoing/completed):");
    private JTextField searchGenreField = field("Genre name:");
    private JTextField unitsField = field("Total units:");
    private JTextField descriptionField = field("Description:");
    private JTextField sourceField = field("Source media ID:");
    private JTextField genreField = field("Genre ID (to add):");
    private JTextField trackField = field("Plan to Start/In Progress/Completed/Dropped:");
    private JTextField progressField = field("Progress:");
    private JTextField ratingField = field("Rating 1-10:");
    private JTextField reviewField = field("Review:");

    public WorkManagementForm(int userID, boolean admin) {
        super("Works Management");
        this.userID = userID;

        // hides admin buttons from regular users
        if (!admin) { 
            hide(genreField); 
            hide(descriptionField); 
        }

        button("Search", new Runnable() {
            @Override
            public void run() {
                searchWorks();
            }
        });

        button("Clear Boxes", new Runnable() {
            @Override
            public void run() {
                clearFields();
            }
        });

        button("View Details", new Runnable() {
            @Override
            public void run() {
                viewDetails();
            }
        });

        button("View Reviews", new Runnable() {
            @Override
            public void run() {
                viewReviews();
            }
        });

        button("Update Progress", new Runnable() {
            @Override
            public void run() {
                updateProgress();
            }
        });

        button("Untrack Work", new Runnable() {
            @Override
            public void run() {
                untrackWork();
            }
        });

        button("Save Review", new Runnable() {
            @Override
            public void run() {
                saveReview();
            }
        });

        button("Delete My Review", new Runnable() {
            @Override
            public void run() {
                deleteReview();
            }
        });

        if (admin) {
            button("Add Work", new Runnable() {
                @Override
                public void run() {
                    addWork();
                }
            });

            button("Update Work", new Runnable() {
                @Override
                public void run() {
                    updateWork();
                }
            });

            button("Delete Work", new Runnable() {
                @Override
                public void run() {
                    deleteWork();
                }
            });
        }
    }

    // every filled in box narrows the results, empty boxes are ignored
    // filters>> title, type, year, release status, total units, genre name
    private void searchWorks() {
        String title = text(titleField);
        String type = text(typeField);
        Integer year = number(yearField);
        String status = text(statusField);
        Integer units = number(unitsField);
        String genre = text(searchGenreField);
        Integer source = number(sourceField);



        if (type != null) {
            type = type.toLowerCase();
            if (!type.equals("anime") && !type.equals("novel") && !type.equals("comic")) {
                message("Type must be anime, novel, or comic.");
                return;
            }
        }

        if (status != null) {
            status = status.toLowerCase();
            if (!status.equals("ongoing") && !status.equals("completed")) {
                message("Release status must be ongoing or completed.");
                return;
            }
        }



        String pattern = "%";
        if (title != null) {
            pattern = "%" + title + "%";
        }

        String sql = "SELECT M.mediaID, M.title, M.type, M.releaseYear, M.releaseStatus, M.totalUnits, M.sourceMediaID, "
            + "COALESCE(T.status, 'Not tracked') AS myStatus "
            + "FROM Media M LEFT JOIN Tracks T ON T.mediaID = M.mediaID AND T.userID = ? "
            + "WHERE M.title ILIKE ? "
            + "AND M.type = COALESCE(?, M.type) "
            + "AND (CAST(? AS integer) IS NULL OR M.releaseYear = ?) "
            + "AND M.releaseStatus = COALESCE(?, M.releaseStatus) "
            + "AND (CAST(? AS integer) IS NULL OR M.totalUnits = ?) "
            + "AND (CAST(? AS integer) IS NULL OR M.sourceMediaID = ?) "
            + "AND (CAST(? AS text) IS NULL OR EXISTS ("
            + "SELECT 1 FROM InGenre I, Genre G "
            + "WHERE I.genreID = G.genreID AND I.mediaID = M.mediaID AND G.name ILIKE ?)) "
            + "ORDER BY M.title";

        show(sql, userID, pattern, type, year, year, status, units, units, source, source, genre, genre);
    }


    // view the details of the given work
    private void viewDetails() {
        Integer mediaID = number(idField);



        if (mediaID == null) {
            message("Enter the Media ID of the work to view details.");
            return;
        }

        if (!exists("No work with ID " + mediaID + " exists.",
                    "SELECT COUNT(*) FROM Media WHERE mediaID = ?", mediaID)) {
            return;
        }
        


        String sql = "SELECT M.title, M.description, "
                   + "(SELECT S.title FROM Media S WHERE S.mediaID = M.sourceMediaID) AS adaptedFrom, "
                   + "(SELECT string_agg(G.name, ', ') FROM InGenre I, Genre G "
                   + "WHERE I.genreID = G.genreID AND I.mediaID = M.mediaID) AS genres, "
                   + "(SELECT ROUND(AVG(R.rating), 2) FROM Review R WHERE R.mediaID = M.mediaID) AS average "
                   + "FROM Media M "
                   + "WHERE M.mediaID = ?";
        show(sql, mediaID);
    }

    
    // view all the reviews forthe given work
    private void viewReviews() {
        Integer mediaID = number(idField);



        if (mediaID == null) {
            message("Enter the Media ID of the work to view its reviews.");
            return;
        }

        if (!exists("No work with ID " + mediaID + " exists.",
                    "SELECT COUNT(*) FROM Media WHERE mediaID = ?", mediaID)) {
            return;
        }



        String sql = "SELECT U.userID, U.username, R.rating, R.reviewText "
                   + "FROM Review R, appUser U "
                   + "WHERE R.userID = U.userID AND R.mediaID = ?";
        show(sql, mediaID);
    }


    // adds a work into the database (ADMIN ONLY)
    private void addWork() {
        String title = text(titleField);
        String type = text(typeField);
        Integer year = number(yearField);
        String status = text(statusField);
        Integer units = number(unitsField);
        String description = text(descriptionField);
        Integer sourceId = number(sourceField);
        Integer genreId = number(genreField);



        if (title == null || type == null || status == null || genreId == null) {
            message("Title, type, release status and genre ID are all required.");
            return;
        }


        // a work is never saved without a genre
        String sql = "WITH NewWork AS (INSERT INTO Media (title, type, releaseYear, releaseStatus, totalUnits, description, sourceMediaID) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING mediaID) "
                   + "INSERT INTO InGenre (mediaID, genreID) SELECT N.mediaID, ? FROM NewWork N";
        change(sql, title, type, year, status, units, description, sourceId, genreId);
    }

    
    // upfdates a work (ADMIN ONLY)
    private void updateWork() {
        String title = text(titleField);
        String type = text(typeField);
        Integer year = number(yearField);
        String status = text(statusField);
        Integer units = number(unitsField);
        String description = text(descriptionField);
        Integer source = number(sourceField);
        Integer mediaID = number(idField);



        if (mediaID == null) {
            message("Enter the Media ID of the work.");
            return;
        }

        if (!exists("No work with ID " + mediaID + " exists.",
                    "SELECT COUNT(*) FROM Media WHERE mediaID = ?", mediaID)) {
            return;
        }



        // blank fields keep their old values
        String sql = "UPDATE Media "
               + "SET title = COALESCE(?, title), "
               + "type = COALESCE(?, type), "
               + "releaseYear = COALESCE(?, releaseYear), "
               + "releaseStatus = COALESCE(?, releaseStatus), "
               + "totalUnits = COALESCE(?, totalUnits), "
               + "description = COALESCE(?, description), "
               + "sourceMediaID = COALESCE(?, sourceMediaID) "
               + "WHERE mediaID = ?";
        change(sql, title, type, year, status, units, description, source, mediaID);
    }


    // deletes a work (deletes all its records too) from the database (ADMIN ONLY)
    private void deleteWork() {
        Integer mediaID = number(idField);



        if (mediaID == null) {
            message("Enter the Media ID of the work to delete it.");
            return;
        }

        if (!exists("No work with ID " + mediaID + " exists.",
                    "SELECT COUNT(*) FROM Media WHERE mediaID = ?", mediaID)) {
            return;
        }



        if (askYesNo("Delete this work?")) {
            // if users have tracked or reviewed it, the database refuses and its reason is shown
            String sql = "DELETE FROM Media WHERE mediaID = ?";
            change(sql, mediaID);
        }
    }


    // update a user's progress on a work
    private void updateProgress() {
        Integer mediaID = number(idField);
        String trackStatus = text(trackField);
        Integer progress = number(progressField);



        if (mediaID == null) {
            message("Enter the Media ID of the work.");
            return;
        }

        if (!exists("No work with ID " + mediaID + " exists.",
                    "SELECT COUNT(*) FROM Media WHERE mediaID = ?", mediaID)) {
            return;
        }

        if (trackStatus == null) {
            message("Enter a status: Plan to Start, In Progress, Completed or Dropped.");
            return;
        }



        String sql = "INSERT INTO Tracks (userID, mediaID, status, currentProgress) VALUES (?, ?, ?, COALESCE(?, 0)) "
                   + "ON CONFLICT (userID, mediaID) DO UPDATE SET status = EXCLUDED.status, "
                   + "currentProgress = EXCLUDED.currentProgress, lastUpdated = CURRENT_DATE";
        change(sql, userID, mediaID, trackStatus, progress);
    }


    // remove any progress from a work
    private void untrackWork() {
        Integer mediaID = number(idField);



        if (mediaID == null) {
            message("Enter the Media ID of the work.");
            return;
        }

        if (!exists("No work with ID " + mediaID + " exists.",
                    "SELECT COUNT(*) FROM Media WHERE mediaID = ?", mediaID)) {
            return;
        }



        String sql = "DELETE FROM Tracks WHERE userID = ? AND mediaID = ?";
        change(sql, userID, mediaID);
    }

    
    // saves the written review
    private void saveReview() {
        Integer mediaID = number(idField);
        Integer rating = number(ratingField);
        String reviewText = text(reviewField);



        if (mediaID == null) {
            message("Enter the Media ID of the work.");
            return;
        }

        if (!exists("No work with ID " + mediaID + " exists.",
                    "SELECT COUNT(*) FROM Media WHERE mediaID = ?", mediaID)) {
            return;
        }

        if (rating == null) {
            message("Enter a rating from 1 to 10.");
            return;
        }

        if (rating < 1 || rating > 10) {
            message("Rating must be between 1 and 10. You entered " + rating + ".");
            return;
        }



        String sql = "INSERT INTO Review (userID, mediaID, rating, reviewText) VALUES (?, ?, ?, ?) "
                   + "ON CONFLICT (userID, mediaID) DO UPDATE SET rating = EXCLUDED.rating, "
                   + "reviewText = EXCLUDED.reviewText, reviewDate = CURRENT_DATE";
        change(sql, userID, mediaID, rating, reviewText);
    }


    // deletes ONLY THE USER's written review
    private void deleteReview() {
        Integer mediaID = number(idField);



        if (mediaID == null) {
            message("Enter the Media ID of the work to delete your review.");
            return;
        }

        if (!exists("No work with ID " + mediaID + " exists.",
                    "SELECT COUNT(*) FROM Media WHERE mediaID = ?", mediaID)) {
            return;
        }



        String sql = "DELETE FROM Review WHERE userID = ? AND mediaID = ?";
        change(sql, userID, mediaID);
    }
}