import javax.swing.JOptionPane;
import javax.swing.JTextField;

public class AdminForm extends BaseForm {
    private final JTextField userField = field("User ID:");
    private final JTextField workField = field("Media ID:");
    private final JTextField listField = field("List ID:");
    private final JTextField genreField = field("Genre ID:");
    private final JTextField nameField = field("Genre name:");
    private final JTextField sourceField = field("Source media ID:");
    

    public AdminForm(int adminId) {
        super("Admin");

        // shows all genres, sorted by name
        button("View Genres", new Runnable() {
            @Override
            public void run() {
                String sql = "SELECT genreID, name FROM Genre ORDER BY name";
                show(sql);
            }
        });


        // clear boxes
        button("Clear Boxes", new Runnable() {
            @Override
            public void run() {
                clearFields();
            }
        });



        // adds a new genre using the name given
        button("Add Genre", new Runnable() {
            @Override
            public void run() {
                String name = text(nameField);

                

                if (name == null) {
                    message("Enter a name to add a new Genre.");
                    return;
                }



                String sql = "INSERT INTO Genre (name) VALUES (?)";
                change(sql, name);
            }
        });


        // changes the name of the genre with the given Genre ID
        button("Rename Genre", new Runnable() {
            @Override
            public void run() {
                String name = text(nameField);
                Integer genreID = number(genreField);



                if (genreID == null || name == null) {
                    message("Enter both a Genre ID and a new name.");
                    return;
                }

                if (!exists("No genre with ID " + genreID + " exists.",
                            "SELECT COUNT(*) FROM Genre WHERE genreID = ?", genreID)) {
                    return;
                }
                


                String sql = "UPDATE Genre SET name = ? WHERE genreID = ?";
                change(sql, name, genreID);
            }
        });


        // deletes a genre, but only if no work uses it
        button("Delete Unused Genre", new Runnable() {
            @Override
            public void run() {
                Integer genreID = number(genreField);



                if (genreID == null) {
                    message("Enter the Genre ID of the genre to delete.");
                    return;
                }

                if (!exists("No genre with ID " + genreID + " exists.",
                            "SELECT COUNT(*) FROM Genre WHERE genreID = ?", genreID)) {
                    return;
                }



                int works = count("SELECT COUNT(*) FROM InGenre WHERE genreID = ?", genreID);
                if (works != 0) {
                    if (works > 0) {
                        message("This genre can't be deleted because " + works + " work(s) use it. Remove it from those works first.");
                    }
                    return;
                }
                


                String sql = "DELETE FROM Genre WHERE genreID = ? "
                           + "AND NOT EXISTS (SELECT 1 FROM InGenre I WHERE I.genreID = ?)";
                confirm(sql, genreID, genreID);
            }
        });


        // links a work to a genre
        button("Add Genre to a Work", new Runnable() {
            @Override
            public void run() {
                Integer mediaID = number(workField);
                Integer genreID = number(genreField);

                

                if (mediaID == null || genreID == null) {
                    message("Enter both the Media ID and the Genre ID.");
                    return;
                }

                if (!exists("No work with ID " + mediaID + " exists.",
                            "SELECT COUNT(*) FROM Media WHERE mediaID = ?", mediaID)) {
                    return;
                }

                if (!exists("No genre with ID " + genreID + " exists.",
                            "SELECT COUNT(*) FROM Genre WHERE genreID = ?", genreID)) {
                    return;
                }



                String sql = "INSERT INTO InGenre (mediaID, genreID) VALUES (?, ?)";
                change(sql, mediaID, genreID);
            }
        });


        // removes a genre from a work, but never a work's last genre
        button("Remove Genre from Work", new Runnable() {
            @Override
            public void run() {
                Integer mediaID = number(workField);
                Integer genreID = number(genreField);



                if (mediaID == null || genreID == null) {
                    message("Enter both the Media ID and the Genre ID.");
                    return;
                }

                if (!exists("Work " + mediaID + " does not have genre " + genreID + ".",
                            "SELECT COUNT(*) FROM InGenre WHERE mediaID = ? AND genreID = ?", mediaID, genreID)) {
                    return;
                }

                if (count("SELECT COUNT(*) FROM InGenre WHERE mediaID = ?", mediaID) == 1) {
                    message("Every work needs at least one genre, so its last genre can't be removed. Add another genre first.");
                    return;
                }



                String sql = "DELETE FROM InGenre WHERE mediaID = ? AND genreID = ? "
                           + "AND (SELECT COUNT(*) FROM InGenre WHERE mediaID = ?) > 1";
                confirm(sql, mediaID, genreID, mediaID);
            }
        });


        // sets which work an adaptation comes from 
        // leave Source media ID blank to clear it
        button("Set Source Work", new Runnable() {
            @Override
            public void run() {
                Integer sourceId = number(sourceField);
                Integer mediaID = number(workField);



                if (mediaID == null) {
                    message("Enter the Media ID of the work.");
                    return;
                }

                if (!exists("No work with ID " + mediaID + " exists.",
                            "SELECT COUNT(*) FROM Media WHERE mediaID = ?", mediaID)) {
                    return;
                }

                if (sourceId != null) {
                    if (!exists("No source work with ID " + sourceId + " exists.",
                                "SELECT COUNT(*) FROM Media WHERE mediaID = ?", sourceId)) {
                        return;
                    }

                    if (sourceId.equals(mediaID)) {
                        message("A work cannot be its own source.");
                        return;
                    }
                }



                String sql = "UPDATE Media SET sourceMediaID = ? WHERE mediaID = ?";
                change(sql, sourceId, mediaID);
            }
        });


        // shows every user with their email and role
        button("View Users", new Runnable() {
            @Override
            public void run() {
                String sql = "SELECT userID, username, email, role FROM appUser ORDER BY userID";
                show(sql);
            }
        });


        // deletes a user and everything they own 
        // (reviews, tracking, lists, follows)
        // cannot delete the admin's own account
        button("Delete User", new Runnable() {
            @Override
            public void run() {
                Integer userID = number(userField);



                if (userID == null) {
                    message("Enter the User ID of the user to delete.");
                    return;
                }

                if (userID.intValue() == adminId) {
                    message("You can't delete your own account.");
                    return;
                }

                if (!exists("No user with ID " + userID + " exists.",
                            "SELECT COUNT(*) FROM appUser WHERE userID = ?", userID)) {
                    return;
                }



                String sql = "DELETE FROM appUser WHERE userID = ? AND userID <> ?";
                confirm(sql, userID, adminId);
            }
        });


        // removes one user's review of a work (spam reviews, etc)
        button("Delete Review", new Runnable() {
            @Override
            public void run() {
                Integer userID = number(userField);
                Integer mediaID = number(workField);



                if (userID == null || mediaID == null) {
                    message("Enter both the User ID and the Media ID of the review.");
                    return;
                }

                if (!exists("User " + userID + " has no review for work " + mediaID + ".",
                            "SELECT COUNT(*) FROM Review WHERE userID = ? AND mediaID = ?", userID, mediaID)) {
                    return;
                }



                String sql = "DELETE FROM Review WHERE userID = ? AND mediaID = ?";
                confirm(sql, userID, mediaID);
            }
        });


        // deletes any list (like ones that breaks the rules, etc)
        button("Delete List", new Runnable() {
            @Override
            public void run() {
                Integer listId = number(listField);



                if (listId == null) {
                    message("Enter the List ID of the list to delete.");
                    return;
                }

                if (!exists("No list with ID " + listId + " exists.",
                            "SELECT COUNT(*) FROM mediaList WHERE listID = ?", listId)) {
                    return;
                }



                String sql = "DELETE FROM mediaList WHERE listID = ?";
                confirm(sql, listId);
            }
        });
    }

    
    private void confirm(String sql, Object... values) {
        int answer = JOptionPane.showConfirmDialog(this, "Are you sure?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            change(sql, values);
        }
    }
}