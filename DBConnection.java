/*
 * DBConnection.java
 * ----------------------------------------
 * REQUIREMENTS:
 * - Add sqlite-jdbc JAR to build path
 * - No external libraries required
 *
 * DATABASE:
 * - File: lostfound.db (auto-created in project root)
 */

package lostandfound;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DBConnection {

    private static final String URL = "jdbc:sqlite:lostfound.db";

    // ===== CONNECT TO DATABASE =====
    public static Connection connect() {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection(URL);

            createTableIfNotExists(conn);

            return conn;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ===== CREATE TABLE IF NOT EXISTS =====
    public static void createTableIfNotExists(Connection conn) {
        try {
            Statement stmt = conn.createStatement();

            // ITEMS TABLE
            String sql = "CREATE TABLE IF NOT EXISTS items ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "type TEXT NOT NULL,"                       // LOST / FOUND
                    + "item_name TEXT NOT NULL,"
                    + "category TEXT,"
                    + "location TEXT,"
                    + "date_reported TEXT,"
                    + "description TEXT,"
                    + "status TEXT DEFAULT 'Open'"               // Open / Resolved
                    + ");";

            stmt.execute(sql);

            stmt.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}