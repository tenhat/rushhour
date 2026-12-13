package rushhour.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.model.Board;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Vehicle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests of reading boards from the level text format.
 */
class LevelParserTest {

    private final LevelParser parser = new LevelParser();

    /**
     * The hardcoded default board is 6 x 12 with 12 vehicles.
     */
    @Test
    void defaultBoardIsSixByTwelve() {
        Board board = parser.defaultBoard();
        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
        assertEquals(12, board.getVehicles().size());
        assertEquals(LevelParser.DEFAULT_LEVEL, board.toLines());
    }

    /**
     * The parser finds each vehicle's start cell, orientation and length.
     */
    @Test
    void parseFindsOrientationAndLength() {
        Board board = parser.parse(List.of("AA.", "..b", "..b", "..b"));
        assertEquals(new Vehicle('A', new Position(0, 0), Orientation.HORIZONTAL, 2), board.getVehicle('A').orElseThrow());
        assertEquals(new Vehicle('b', new Position(1, 2), Orientation.VERTICAL, 3), board.getVehicle('b').orElseThrow());
    }

    /**
     * Rows of different lengths are not a valid level.
     */
    @Test
    void unevenRowsFail() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(List.of("AA..", "...")));
    }

    /**
     * An empty level is not valid.
     */
    @Test
    void emptyLevelFails() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(List.of()));
    }

    /**
     * A vehicle must cover at least two cells.
     */
    @Test
    void singleCellVehicleFails() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(List.of("A...")));
    }

    /**
     * A vehicle must be a straight line.
     */
    @Test
    void bentVehicleFails() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(List.of("AA.", ".A.")));
    }

    /**
     * A vehicle must cover neighbouring cells.
     */
    @Test
    void brokenVehicleFails() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(List.of("A.A.")));
    }

    /**
     * A level file is read with its blank lines skipped.
     *
     * @param dir a temporary directory for the level file
     * @throws IOException if the file cannot be written or read
     */
    @Test
    void readFromFileSkipsBlankLines(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("level.txt");
        Files.writeString(file, "AA..\n..BB\n\n");
        assertEquals(List.of("AA..", "..BB"), parser.read(file).toLines());
    }
}
