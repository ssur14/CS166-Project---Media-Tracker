// drops and recreates all project tables

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    public static void main(String[] args) {
        initializeDatabase();
    }

    public static void initializeDatabase() {
        String[] files = {"createTables.sql", "data.sql", "rules.sql"}; 

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            conn.setAutoCommit(false);
            System.out.println("Connected to database successfully!");

            for (String file : files) {
                String sql = new String(Files.readAllBytes(Paths.get("sql", file)), "UTF-8");

                // data.sql has test cases after this marker that are meant to fail
                if (file.equals("data.sql")) {
                    int tests = sql.indexOf("-- Fails");
                    if (tests >= 0) {
                        sql = sql.substring(0, tests);
                    }
                }

                stmt.execute(sql);
                System.out.println(file + " ran successfully!");
            }

            conn.commit();
            System.out.println("Database initialized.");

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Could not read SQL file: " + e.getMessage());
        }
    }
}