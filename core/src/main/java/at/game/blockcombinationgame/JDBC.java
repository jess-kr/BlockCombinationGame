package at.game.blockcombinationgame;


import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class JDBC {

    private static final String DB_URL = "jdbc:sqlite:../data/ScoreBoard.db";
    private Connection conn;

    public JDBC() {
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection(DB_URL);
            createTable();
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Failed to open database: " + e.getMessage());
        }
    }

    private void createTable() throws SQLException {
        System.out.println("Creating table...");
        String sql = """
                CREATE TABLE IF NOT EXISTS scores (
                    id        INTEGER PRIMARY KEY AUTOINCREMENT,
                    name      TEXT    NOT NULL,
                    score     INTEGER NOT NULL,
                    level     INTEGER NOT NULL,
                    lines     INTEGER NOT NULL,
                    timestamp TEXT    NOT NULL
                )
                """;
        conn.createStatement().execute(sql);
        System.out.println("Table ready.");
    }

    public void saveScore(String name, int score, int level, int lines) {
        System.out.println("Saving score for: " + name + " score=" + score);
        if (conn == null) {
            System.err.println("Cannot save — connection is null!");
            return;
        }
        String sql = "INSERT INTO scores (name, score, level, lines, timestamp) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, score);
            ps.setInt(3, level);
            ps.setInt(4, lines);
            ps.setString(5, Instant.now().toString());
            int rows = ps.executeUpdate();
            System.out.println("Rows inserted: " + rows);

        } catch (SQLException e) {
            System.err.println("Failed to save score: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<ScoreEntry> getTopScoresList(int limit) {
        List<ScoreEntry> entries = new ArrayList<>();
        String sql = "SELECT name, score, level, lines, timestamp FROM scores ORDER BY score DESC LIMIT ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                entries.add(new ScoreEntry(
                        rs.getString("name"),
                        rs.getInt("score"),
                        rs.getInt("level"),
                        rs.getInt("lines"),
                        rs.getString("timestamp")));
            }
        } catch (SQLException e) {
            System.err.println("Failed to fetch scores: " + e.getMessage());
        }
        return entries;
    }

    public ResultSet getTopScores(int limit) throws SQLException {
        String sql = "SELECT name, score, level, lines, timestamp FROM scores ORDER BY score DESC LIMIT ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, limit);
        return ps.executeQuery();
    }

    public void close() {
        try {
            if (conn != null)
                conn.close();
        } catch (SQLException e) {
            System.err.println("Failed to close database: " + e.getMessage());
        }
    }
}