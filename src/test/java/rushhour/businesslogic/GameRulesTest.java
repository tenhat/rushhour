package rushhour.businesslogic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rushhour.io.LevelParser;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.Orientation;
import rushhour.model.Player;
import rushhour.model.Position;
import rushhour.model.Vehicle;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of the game rules: legal slides, exits, winning, the one-turn state space and playable boards.
 */
class GameRulesTest {

    private final LevelParser parser = new LevelParser();
    private GameRules rules;
    private Board blocked;
    private Board open;

    /**
     * Creates the fixture before each test.
     */
    @BeforeEach
    void setUp() {
        rules = new GameRules();
        blocked = parser.parse(List.of(
                "AA.b.",
                "...b.",
                "cc.BB"));
        open = parser.parse(List.of(
                "..AA",
                "BB.."));
    }

    /**
     * Only the free slides are legal; no vehicle may leave the board except a hero through its own exit.
     */
    @Test
    void legalMovesOfHumanOnBlockedBoard() {
        assertEquals(Set.of(
                        new Move('A', Direction.RIGHT, 1),
                        new Move('B', Direction.LEFT, 1),
                        new Move('c', Direction.RIGHT, 1)),
                Set.copyOf(rules.legalMoves(blocked, Player.HUMAN)));
    }

    /**
     * The machine has the same three slides on the blocked board.
     */
    @Test
    void legalMovesOfMachineOnBlockedBoard() {
        assertEquals(3, rules.legalMoves(blocked, Player.MACHINE).size());
    }

    /**
     * A player may drive only its own hero car out, and only through its own exit; long slides are listed one by one.
     */
    @Test
    void legalMovesIncludeOwnExitOnly() {
        assertEquals(Set.of(
                        new Move('A', Direction.RIGHT, 1),
                        new Move('A', Direction.LEFT, 1),
                        new Move('A', Direction.LEFT, 2),
                        new Move('B', Direction.RIGHT, 1),
                        new Move('B', Direction.RIGHT, 2)),
                Set.copyOf(rules.legalMoves(open, Player.HUMAN)));
        assertTrue(rules.legalMoves(open, Player.MACHINE).contains(new Move('B', Direction.LEFT, 1)));
        assertFalse(rules.legalMoves(open, Player.MACHINE).contains(new Move('A', Direction.RIGHT, 1)));
    }

    /**
     * The exit slide is listed with the distance that takes the hero car out.
     */
    @Test
    void exitMoveDistanceCountsFreeCellsToTheEdge() {
        Board board = parser.parse(List.of("AA..", "BB.."));
        assertTrue(rules.legalMoves(board, Player.HUMAN).contains(new Move('A', Direction.RIGHT, 3)));
    }

    /**
     * A legal slide moves the vehicle and keeps the others.
     */
    @Test
    void applySlidesVehicle() {
        Board after = rules.apply(blocked, new Move('A', Direction.RIGHT, 1), Player.HUMAN);
        assertEquals(new Position(0, 1), after.getVehicle('A').orElseThrow().start());
        assertEquals(blocked.getVehicles().size(), after.getVehicles().size());
    }

    /**
     * A vehicle can slide over several free cells in one turn.
     */
    @Test
    void applyLongSlide() {
        Board after = rules.apply(open, new Move('A', Direction.LEFT, 2), Player.HUMAN);
        assertEquals(new Position(0, 0), after.getVehicle('A').orElseThrow().start());
    }

    /**
     * A move returns a new board and leaves the old one unchanged.
     */
    @Test
    void applyDoesNotChangeOriginalBoard() {
        rules.apply(blocked, new Move('A', Direction.RIGHT, 1), Player.HUMAN);
        assertEquals(new Position(0, 0), blocked.getVehicle('A').orElseThrow().start());
    }

    /**
     * A vehicle cannot jump over another vehicle.
     */
    @Test
    void applyRejectsBlockedPath() {
        assertThrows(IllegalArgumentException.class,
                () -> rules.apply(blocked, new Move('A', Direction.RIGHT, 2), Player.HUMAN));
    }

    /**
     * A vehicle cannot move across its own axis.
     */
    @Test
    void applyRejectsWrongAxis() {
        assertThrows(IllegalArgumentException.class,
                () -> rules.apply(blocked, new Move('A', Direction.UP, 1), Player.HUMAN));
    }

    /**
     * A slide must be at least one cell long.
     */
    @Test
    void applyRejectsZeroDistance() {
        assertThrows(IllegalArgumentException.class,
                () -> rules.apply(blocked, new Move('A', Direction.RIGHT, 0), Player.HUMAN));
    }

    /**
     * A move of a vehicle that is not on the board is rejected.
     */
    @Test
    void applyRejectsUnknownVehicle() {
        assertThrows(IllegalArgumentException.class,
                () -> rules.apply(blocked, new Move('z', Direction.RIGHT, 1), Player.HUMAN));
    }

    /**
     * An obstacle cannot leave the board.
     */
    @Test
    void applyRejectsLeavingBoardWithObstacle() {
        assertThrows(IllegalArgumentException.class,
                () -> rules.apply(blocked, new Move('b', Direction.UP, 1), Player.HUMAN));
    }

    /**
     * The human cannot drive the machine's hero car out through the machine's exit.
     */
    @Test
    void applyRejectsOpponentHeroThroughItsExit() {
        assertThrows(IllegalArgumentException.class,
                () -> rules.apply(open, new Move('B', Direction.LEFT, 1), Player.HUMAN));
    }

    /**
     * A hero car cannot leave through the opposite edge.
     */
    @Test
    void applyRejectsOwnHeroThroughWrongEdge() {
        assertThrows(IllegalArgumentException.class,
                () -> rules.apply(open, new Move('A', Direction.LEFT, 3), Player.HUMAN));
    }

    /**
     * The human wins when hero car A leaves through the right edge.
     */
    @Test
    void humanWinsByLeavingThroughRightEdge() {
        Board after = rules.apply(open, new Move('A', Direction.RIGHT, 5), Player.HUMAN);
        assertTrue(rules.hasWon(after, Player.HUMAN));
        assertFalse(rules.hasWon(after, Player.MACHINE));
    }

    /**
     * The machine wins when hero car B leaves through the left edge.
     */
    @Test
    void machineWinsByLeavingThroughLeftEdge() {
        Board after = rules.apply(open, new Move('B', Direction.LEFT, 1), Player.MACHINE);
        assertTrue(rules.hasWon(after, Player.MACHINE));
    }

    /**
     * Nobody has won while both hero cars are on the board.
     */
    @Test
    void noWinnerAtStart() {
        assertFalse(rules.hasWon(blocked, Player.HUMAN));
        assertFalse(rules.hasWon(blocked, Player.MACHINE));
    }

    /**
     * The state space has one distinct new board per legal move, so a uniform choice of a state is a uniform choice of a move.
     */
    @Test
    void nextStatesAreOnePerLegalMoveAndDistinct() {
        Board board = parser.defaultBoard();
        List<Board> states = rules.nextStates(board, Player.MACHINE);
        assertEquals(rules.legalMoves(board, Player.MACHINE).size(), states.size());
        assertEquals(states.size(), new HashSet<>(states).size());
        assertFalse(states.contains(board));
    }

    /**
     * The state space is empty when no vehicle can move.
     */
    @Test
    void nextStatesEmptyWhenNothingCanMove() {
        Board board = parser.parse(List.of("AABB"));
        assertTrue(rules.nextStates(board, Player.MACHINE).isEmpty());
    }

    /**
     * The default board has both hero cars on their exit axis.
     */
    @Test
    void defaultBoardIsPlayable() {
        rules.checkPlayable(parser.defaultBoard());
    }

    /**
     * A board without hero car B cannot be played.
     */
    @Test
    void boardWithoutMachineHeroIsNotPlayable() {
        Board board = parser.parse(List.of("AA.."));
        assertThrows(IllegalArgumentException.class, () -> rules.checkPlayable(board));
    }

    /**
     * A vertical hero car can never reach a side exit, so the board cannot be played.
     */
    @Test
    void verticalHeroIsNotPlayable() {
        Board board = Board.empty(3, 3)
                .withVehicle(new Vehicle('A', new Position(0, 0), Orientation.VERTICAL, 2))
                .withVehicle(new Vehicle('B', new Position(2, 1), Orientation.HORIZONTAL, 2));
        assertThrows(IllegalArgumentException.class, () -> rules.checkPlayable(board));
    }
}
