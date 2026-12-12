import javax.swing.JTextField;

public class ReportForm extends BaseForm {
    private final JTextField genreField = field("Genre:");
    private final JTextField typeField = field("Type (optional):");

    public ReportForm(int userID) {
        super("Stats & Recommendations");



        // works the user has added, with status, progress, and total units
        // most recent update first
        // multi table join req + ordering
        button("My Added Works", new Runnable() {
            @Override
            public void run() {
                String sql = "SELECT M.mediaID, M.title, T.status, T.currentProgress, M.totalUnits, T.lastUpdated "
                           + "FROM Tracks T, Media M "
                           + "WHERE T.mediaID = M.mediaID AND T.userID = ? "
                           + "ORDER BY T.lastUpdated DESC";
                show(sql, userID);
            }
        });



        // the 10 highest rated works, counting only works with at least 5 reviews
        // can optionally limit to one type or genre
        // ranking req + aggregate req + multi table join req
        button("Top 10 Rated Works", new Runnable() {
            @Override
            public void run() {
                String type = text(typeField);
                String genre = text(genreField);

                String sql = "SELECT M.title, ROUND(AVG(R.rating), 2) AS average, COUNT(*) AS reviews "
                           + "FROM Media M, Review R "
                           + "WHERE M.mediaID = R.mediaID AND M.type = COALESCE(?, M.type) "
                           + "AND (CAST(? AS text) IS NULL OR EXISTS ("
                           + "SELECT 1 FROM InGenre I, Genre G "
                           + "WHERE I.genreID = G.genreID AND I.mediaID = M.mediaID AND G.name ILIKE ?)) "
                           + "GROUP BY M.mediaID, M.title "
                           + "HAVING COUNT(*) >= 5 "
                           + "ORDER BY average DESC LIMIT 10";
                show(sql, type, genre, genre);
            }
        });



        // lists works in a genre user types that the user hasn't tracked yet
        // subquery req + multi table join req
        button("Discover New Works", new Runnable() {
            @Override
            public void run() {
                String genre = text(genreField);



                if (genre == null) {
                    message("Enter a genre name.");
                    return;
                }



                String sql = "SELECT M.mediaID, M.title "
                           + "FROM Media M, InGenre I, Genre G "
                           + "WHERE M.mediaID = I.mediaID AND I.genreID = G.genreID AND G.name ILIKE ? "
                           + "AND NOT EXISTS (SELECT 1 FROM Tracks T WHERE T.mediaID = M.mediaID AND T.userID = ?)";
                show(sql, genre, userID);
            }
        });



        // returns a count per format (anime, novel, comic)
        // aggregate req
        button("Amount of Works Completed by Format", new Runnable() {
            @Override
            public void run() {
                String sql = "SELECT M.type, COUNT(*) AS completed "
                           + "FROM Tracks T, Media M "
                           + "WHERE T.mediaID = M.mediaID AND T.userID = ? AND T.status = 'Completed' "
                           + "GROUP BY M.type";
                show(sql, userID);
            }
        });



        // the genres that the user has rated the most
        // aggregate req + additional query
        button("My Most Rated Genres", new Runnable() {
            @Override
            public void run() {
                String sql = "SELECT G.name, COUNT(*) AS rated "
                           + "FROM Review R, InGenre I, Genre G "
                           + "WHERE R.mediaID = I.mediaID AND I.genreID = G.genreID AND R.userID = ? "
                           + "GROUP BY G.genreID, G.name "
                           + "ORDER BY rated DESC, G.name";
                show(sql, userID);
            }
        });



        // finds lists where user has completed every work in them
        // complex condition >> condition across all related records req 
        button("Lists I've Completed", new Runnable() {
            @Override
            public void run() {
                String sql = "SELECT L.listID, L.name "
                           + "FROM mediaList L "
                           + "WHERE (L.isPublic OR L.userID = ?) "
                           + "AND EXISTS (SELECT 1 FROM Contains C WHERE C.listID = L.listID) "
                           + "AND NOT EXISTS (SELECT 1 FROM Contains C WHERE C.listID = L.listID "
                           + "AND NOT EXISTS (SELECT 1 FROM Tracks T "
                           + "WHERE T.userID = ? AND T.mediaID = C.mediaID AND T.status = 'Completed'))";
                show(sql, userID, userID);
            }
        });
    }
}