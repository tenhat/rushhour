package rushhour.db;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rushhour.io.LevelParser;
import rushhour.model.Board;

import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests of saving and loading boards through JDBC, on a fresh in-memory H2 database per test.
 */
class BoardRepositoryTest {

    private BoardRepository repository;
    private final Board board = new LevelParser().defaultBoard();

    /**
     * Creates the fixture before each test.
     *
     * @throws SQLException if the database operation fails
     */
    @BeforeEach
    void setUp() throws SQLException {
        repository = new BoardRepository("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
    }

    /**
     * A saved board is loaded back unchanged.
     *
     * @throws SQLException if the database operation fails
     */
    @Test
    void savedBoardCanBeLoaded() throws SQLException {
        repository.save("first", board);
        assertEquals(Optional.of(board), repository.load("first"));
    }

    /**
     * Loading an unknown name gives an empty result.
     *
     * @throws SQLException if the database operation fails
     */
    @Test
    void missingBoardIsEmpty() throws SQLException {
        assertEquals(Optional.empty(), repository.load("none"));
    }

    /**
     * A name can be used only once; the first board stays saved.
     *
     * @throws SQLException if the database operation fails
     */
    @Test
    void saveWithUsedNameFailsAndKeepsTheFirstBoard() throws SQLException {
        repository.save("first", board);
        assertThrows(SQLException.class, () -> repository.save("first", Board.empty(2, 3)));
        assertEquals(Optional.of(board), repository.load("first"));
    }
}
