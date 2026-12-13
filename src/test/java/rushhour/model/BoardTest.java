package rushhour.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of the board and its value objects: adding, removing, validation and printing.
 */
class BoardTest {

    private final Vehicle car = new Vehicle('c', Position.parse("b2"), Orientation.VERTICAL, 2);

    /**
     * Adding a vehicle covers its cells.
     */
    @Test
    void addVehicle() {
        Board board = Board.empty(3, 4).withVehicle(car);
        assertEquals(List.of("....", ".c..", ".c.."), board.toLines());
        assertEquals(car, board.vehicleAt(new Position(2, 1)).orElseThrow());
        assertFalse(board.isFree(new Position(1, 1)));
        assertTrue(board.isFree(new Position(0, 0)));
    }

    /**
     * Removing the only vehicle gives the empty board.
     */
    @Test
    void removeVehicle() {
        Board board = Board.empty(3, 4).withVehicle(car).withoutVehicle('c');
        assertEquals(Board.empty(3, 4), board);
    }

    /**
     * Removing a vehicle that is not on the board fails.
     */
    @Test
    void removeUnknownVehicleFails() {
        assertThrows(IllegalArgumentException.class, () -> Board.empty(3, 4).withoutVehicle('c'));
    }

    /**
     * A vehicle must fit on the board.
     */
    @Test
    void vehicleOutsideFails() {
        Vehicle tooLow = new Vehicle('d', Position.parse("a3"), Orientation.VERTICAL, 2);
        assertThrows(IllegalArgumentException.class, () -> Board.empty(3, 4).withVehicle(tooLow));
    }

    /**
     * Two vehicles cannot overlap.
     */
    @Test
    void overlappingVehiclesFail() {
        Vehicle crossing = new Vehicle('d', Position.parse("a2"), Orientation.HORIZONTAL, 3);
        assertThrows(IllegalArgumentException.class, () -> Board.empty(3, 4).withVehicle(car).withVehicle(crossing));
    }

    /**
     * Two vehicles cannot have the same id.
     */
    @Test
    void duplicateIdFails() {
        Vehicle same = new Vehicle('c', Position.parse("d1"), Orientation.VERTICAL, 2);
        assertThrows(IllegalArgumentException.class, () -> Board.empty(3, 4).withVehicle(car).withVehicle(same));
    }

    /**
     * The board needs at least one row and at most 26 columns.
     */
    @Test
    void invalidSizeFails() {
        assertThrows(IllegalArgumentException.class, () -> Board.empty(0, 4));
        assertThrows(IllegalArgumentException.class, () -> Board.empty(4, 27));
    }

    /**
     * A vehicle needs a letter id and a length of at least 2.
     */
    @Test
    void invalidVehicleFails() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('c', Position.parse("a1"), Orientation.VERTICAL, 1));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('1', Position.parse("a1"), Orientation.VERTICAL, 2));
    }

    /**
     * Equal boards have equal hash codes; boards of different sizes differ.
     */
    @Test
    void equalBoardsHaveEqualHashCodes() {
        assertEquals(Board.empty(3, 4).withVehicle(car).hashCode(), Board.empty(3, 4).withVehicle(car).hashCode());
        assertNotEquals(Board.empty(3, 4), Board.empty(4, 3));
    }

    /**
     * Cell names such as d3 are parsed and printed.
     */
    @Test
    void cellNames() {
        assertEquals(new Position(2, 3), Position.parse("d3"));
        assertEquals("d3", new Position(2, 3).toString());
        assertThrows(IllegalArgumentException.class, () -> Position.parse("3d"));
    }

    /**
     * Directions and orientations are parsed from the user notation.
     */
    @Test
    void directionAndOrientationParsing() {
        assertEquals(Direction.RIGHT, Direction.fromString("r"));
        assertEquals(Direction.DOWN, Direction.fromString("down"));
        assertThrows(IllegalArgumentException.class, () -> Direction.fromString("x"));
        assertEquals(Orientation.VERTICAL, Orientation.fromString("v"));
        assertThrows(IllegalArgumentException.class, () -> Orientation.fromString("x"));
    }

    /**
     * The printed board shows column letters and row numbers.
     */
    @Test
    void printedBoardHasCellNames() {
        String printed = Board.empty(2, 3).withVehicle(new Vehicle('A', Position.parse("a2"), Orientation.HORIZONTAL, 2)).toString();
        assertEquals("    a b c \n 1  . . . \n 2  A A . \n", printed);
    }
}
