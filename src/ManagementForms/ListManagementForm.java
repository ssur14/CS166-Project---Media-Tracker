import javax.swing.JOptionPane;
import javax.swing.JTextField;

public class ListManagementForm extends BaseForm {
    private final JTextField listField = field("List ID:");
    private final JTextField workField = field("Media ID:");
    private final JTextField nameField = field("Name:");
    private final JTextField descriptionField = field("Description:");
    private final JTextField publicField = field("Public (true/false):");
    private final int userID;

    public ListManagementForm(int userID) {
        super("List Management");
        this.userID = userID;


        // shows a list of all the PUBLIC lists in the database + any PRIVATE lists the user owns
        button("Browse Lists", new Runnable() {
            @Override
            public void run() {
                String sql = "SELECT L.listID, L.name, L.description, L.isPublic, L.userID = ? AS mine, "
                        + "EXISTS (SELECT 1 FROM follows F WHERE F.listID = L.listID AND F.userID = ?) AS following "
                        + "FROM mediaList L "
                        + "WHERE L.isPublic OR L.userID = ?";
                show(sql, userID, userID, userID);
            }
        });


        // clears search boxes
        button("Clear Boxes", new Runnable() {
            @Override
            public void run() {
                clearFields();
            }
        });


        // view a given list
        button("View List", new Runnable() {
            @Override
            public void run() {
                Integer listID = number(listField);



                if (listID == null) {
                    message("Enter the List ID of the list you want to view.");
                    return;
                }

                if (!exists("No list with ID " + listID + " exists.",
                            "SELECT COUNT(*) FROM mediaList WHERE listID = ?", listID)) {
                    return;
                }


                String sql = "SELECT M.mediaID, M.title "
                           + "FROM Contains C, Media M, mediaList L "
                           + "WHERE C.mediaID = M.mediaID AND C.listID = L.listID "
                           + "AND L.listID = ? AND (L.isPublic OR L.userID = ?)";
                show(sql, listID, userID);
            }
        });
        

        // creates a list
        button("Create List", new Runnable() {
            @Override
            public void run() {
                String name = text(nameField);
                String description = text(descriptionField);



                if (name == null) {
                    message("You must enter a name for the new list.");
                    return;
                }

                // a blank box creates a private list
                Boolean isPublic = Boolean.FALSE;
                String publicText = text(publicField);
                if (publicText != null) {
                    isPublic = readPublic(publicText);
                    if (isPublic == null) {
                        message("Public must be true or false.");
                        return;
                    }
                }



                String sql = "INSERT INTO mediaList (name, description, isPublic, userID) VALUES (?, ?, ?, ?)";
                change(sql, name, description, isPublic, userID);
            }
        });



        button("Update List", new Runnable() {
            @Override
            public void run() {
                updateList();
            }
        });



        button("Delete List", new Runnable() {
            @Override
            public void run() {
                deleteList();
            }
        });


        // adds a work into a given list
        button("Add Work", new Runnable() {
            @Override
            public void run() {
                Integer mediaID = number(workField);
                Integer listID = number(listField);



                if (mediaID == null || listID == null) {
                    message("Enter the Media ID and listID.");
                    return;
                }

                if (!exists("No work with ID " + mediaID + " exists.",
                            "SELECT COUNT(*) FROM Media WHERE mediaID = ?", mediaID)) {
                    return;
                }

                if (!exists("No list with ID " + listID + " exists.",
                            "SELECT COUNT(*) FROM mediaList WHERE listID = ?", listID)) {
                    return;
                }



                String sql = "INSERT INTO Contains (listID, mediaID) "
                           + "SELECT L.listID, ? FROM mediaList L "
                           + "WHERE L.listID = ? AND L.userID = ?";
                change(sql, mediaID, listID, userID);
            }
        });


        // removes a work from a given list
        button("Remove Work", new Runnable() {
            @Override
            public void run() {
                Integer mediaID = number(workField);
                Integer listID = number(listField);



                if (mediaID == null || listID == null) {
                    message("Enter the Media ID and listID.");
                    return;
                }

                if (!exists("No work with ID " + mediaID + " exists.",
                            "SELECT COUNT(*) FROM Media WHERE mediaID = ?", mediaID)) {
                    return;
                }

                if (!exists("No list with ID " + listID + " exists.",
                            "SELECT COUNT(*) FROM mediaList WHERE listID = ?", listID)) {
                    return;
                }



                String sql = "DELETE FROM Contains "
                           + "WHERE mediaID = ? AND listID IN ("
                           + "SELECT L.listID FROM mediaList L WHERE L.listID = ? AND L.userID = ?)";
                change(sql, mediaID, listID, userID);
            }
        });


        // follows a given list
        button("Follow", new Runnable() {
            @Override
            public void run() {
                Integer listID = number(listField);



                if (listID == null) {
                    message("Enter the List ID of the list to follow.");
                    return;
                }

                if (!exists("No list with ID " + listID + " exists.",
                            "SELECT COUNT(*) FROM mediaList WHERE listID = ?", listID)) {
                    return;
                }



                String sql = "INSERT INTO Follows (userID, listID) "
                           + "SELECT ?, L.listID FROM mediaList L "
                           + "WHERE L.listID = ? AND L.isPublic AND L.userID <> ?";
                change(sql, userID, listID, userID);
            }
        });


        // unfollows a given list
        button("Unfollow", new Runnable() {
            @Override
            public void run() {
                Integer listID = number(listField);



                if (listID == null) {
                    message("Enter the List ID of the list to unfollow.");
                    return;
                }

                if (!exists("No list with ID " + listID + " exists.",
                            "SELECT COUNT(*) FROM mediaList WHERE listID = ?", listID)) {
                    return;
                }



                String sql = "DELETE FROM Follows WHERE userID = ? AND listID = ?";
                change(sql, userID, listID);
            }
        });
    }


    // updates the name, description, or privacy of a users own list
    private void updateList() {
        String name = text(nameField);
        String description = text(descriptionField);
        Integer listID = number(listField);

        // a blank box keeps the current setting
        Boolean isPublic = null;
        String publicText = text(publicField);
        if (publicText != null) {
            isPublic = readPublic(publicText);
            if (isPublic == null) {
                message("Public must be true or false.");
                return;
            }
        }



        if (listID == null) {
            message("Enter the List ID of the list to update.");
            return;
        }

        if (!exists("No list with ID " + listID + " exists.",
        "SELECT COUNT(*) FROM mediaList WHERE listID = ?", listID)) {
            return;
        }



        // making a list private also removes its followers (only if the list is the user's)
        String sql = "WITH Removed AS (DELETE FROM Follows "
                   + "WHERE listID = ? AND ? = FALSE "
                   + "AND EXISTS (SELECT 1 FROM mediaList L WHERE L.listID = ? AND L.userID = ?)) "
                   + "UPDATE mediaList "
                   + "SET name = COALESCE(?, name), description = COALESCE(?, description), "
                   + "isPublic = COALESCE(?, isPublic) "
                   + "WHERE listID = ? AND userID = ?";
        change(sql, listID, isPublic, listID, userID, name, description, isPublic, listID, userID);
    }

    

    // helper for privacy settings
    // returns true/false for the text "true" or "false" (any capitals)
    // else null
    private Boolean readPublic(String text) {
        if (text.equalsIgnoreCase("true")) {
            return Boolean.TRUE;
        }
        if (text.equalsIgnoreCase("false")) {
            return Boolean.FALSE;
        }
        return null;
    }


    // deletes a user's own list
    private void deleteList() {
        Integer listID = number(listField);



        if (listID == null) {
            message("Enter the List ID of the list to delete.");
            return;
        }

        if (!exists("No list with ID " + listID + " exists.",
        "SELECT COUNT(*) FROM mediaList WHERE listID = ?", listID)) {
            return;
        }



        if (count("SELECT COUNT(*) FROM mediaList WHERE listID = ? AND userID = ?", listID, userID) == 0) {
            message("You can only delete your own lists.");
            return;
        }

        if (askYesNo("Delete this list?")) {
            String sql = "DELETE FROM mediaList WHERE listID = ? AND userID = ?";
            change(sql, listID, userID);
        }
    }
}