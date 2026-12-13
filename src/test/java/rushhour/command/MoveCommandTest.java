package rushhour.command;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rushhour.businesslogic.GameRules;
import rushhour.businesslogic.MachinePlayer;
import rushhour.io.LevelParser;
import rushhour.model.Board;
import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests of the game flow: PLAY, the human move, the machine answer and the end of a game.
 */
class MoveCommandTest {

    private final LevelParser parser = new LevelParser();
    private final GameRules rules = new GameRules();
    private Board start;
    private GameState state;

    /**
     * Creates the fixture before each test.
     */
    @BeforeEach
    void setUp() {
        start = parser.parse(List.of("..AA", "BB.."));
        state = new GameState(start);
        new PlayCommand(rules).apply(state, null);
    }

    /**
     * Runs a command on the state with one input line.
     *
     * @param command the command
     * @param input   the line typed by the user
     */
    private void move(Command command, String input) {
        command.apply(state, command.match(input));
    }

    /**
     * PLAY switches to the PLAYING phase and remembers the edited board.
     */
    @Test
    void playStartsTheGame() {
        assertEquals(GamePhase.PLAYING, state.getPhase());
        assertEquals(start, state.getEditedBoard());
    }

    /**
     * After the human wins, the phase returns to EDIT with the edited board.
     */
    @Test
    void humanWinEndsTheGameAndRestoresTheEditedBoard() {
        move(new MoveCommand(rules, new MachinePlayer(rules, states -> states.get(0))), "MOVE A R 1");
        assertEquals(GamePhase.EDIT, state.getPhase());
        assertEquals(start, state.getBoard());
    }

    /**
     * After a legal human move the machine moves once.
     */
    @Test
    void machineAnswersAfterHumanMove() {
        Board expected = parser.parse(List.of(".AA.", "BB.."));
        move(new MoveCommand(rules, new MachinePlayer(rules, states -> expected)), "move A L 1");
        assertEquals(GamePhase.PLAYING, state.getPhase());
        assertEquals(expected, state.getBoard());
    }

    /**
     * After the machine wins, the phase returns to EDIT with the edited board.
     */
    @Test
    void machineWinEndsTheGame() {
        Board machineWon = parser.parse(List.of(".AA.", "...."));
        move(new MoveCommand(rules, new MachinePlayer(rules, states -> machineWon)), "MOVE A LEFT 1");
        assertEquals(GamePhase.EDIT, state.getPhase());
        assertEquals(start, state.getBoard());
    }

    /**
     * An illegal human move is rejected and the board stays the same.
     */
    @Test
    void illegalMoveIsRejected() {
        Command command = new MoveCommand(rules, new MachinePlayer(rules, states -> states.get(0)));
        assertThrows(IllegalArgumentException.class, () -> move(command, "MOVE A U 1"));
        assertEquals(start, state.getBoard());
    }

    /**
     * MOVE accepts full and short directions and is not allowed while editing.
     */
    @Test
    void commandSyntaxAndPhase() {
        Command command = new MoveCommand(rules, new MachinePlayer(rules, states -> states.get(0)));
        assertNotNull(command.match("MOVE c down 2"));
        assertNull(command.match("MOVE c sideways 2"));
        assertFalse(command.isApplicableInPhase(GamePhase.EDIT));
    }

    /**
     * PLAY refuses a board without hero cars and stays in EDIT.
     */
    @Test
    void playRejectsBoardWithoutHeroes() {
        GameState editing = new GameState(Board.empty(3, 3));
        assertThrows(IllegalArgumentException.class, () -> new PlayCommand(rules).apply(editing, null));
        assertEquals(GamePhase.EDIT, editing.getPhase());
    }
}
