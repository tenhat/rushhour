package rushhour.db;

import rushhour.io.LevelParser;
import rushhour.model.Board;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * Data access object for the edited boards, stored in a relational database through JDBC.
 * A board is saved under a name as its rows in the level text format.
 */
public class BoardRepository {

    private final String jdbcUrl;
    private final LevelParser parser = new LevelParser();

    /**
     * Creates the repository and the table if it does not exist yet.
     *
     * @param jdbcUrl the database URL, for example "jdbc:h2:./rushhour"
     * @throws SQLException if the database cannot be reached
     */
    public BoardRepository(String jdbcUrl) throws SQLException {
        this.jdbcUrl = jdbcUrl;
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS SAVED_BOARD (
                        NAME VARCHAR(40) PRIMARY KEY,
                        LAYOUT VARCHAR(2700) NOT NULL)""");
        }
    }

    /**
     * Saves a board under a new name.
     *
     * @param name  the name of the board
     * @param board the board
     * @throws SQLException if the database operation fails, for example if the name is already used
     */
    public void save(String name, Board board) throws SQLException {
        String sql = "INSERT INTO SAVED_BOARD (NAME, LAYOUT) VALUES (?, ?)";
        try (Connection conn = connect(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, name);
            pst.setString(2, String.join("\n", board.toLines()));
            pst.executeUpdate();
        }
    }

    /**
     * Loads a board by name.
     *
     * @param name the name of the board
     * @return the board, or empty if there is no board with this name
     * @throws SQLException if the database operation fails
     */
    public Optional<Board> load(String name) throws SQLException {
        try (Connection conn = connect();
             PreparedStatement pst = conn.prepareStatement("SELECT LAYOUT FROM SAVED_BOARD WHERE NAME = ?")) {
            pst.setString(1, name);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() ? Optional.of(parser.parse(List.of(rs.getString("LAYOUT").split("\n")))) : Optional.empty();
            }
        }
    }

    /**
     * Opens a connection to the database.
     *
     * @return a new connection
     * @throws SQLException if the connection fails
     */
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, "sa", "");
    }
}
