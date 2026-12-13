package rushhour.command;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rushhour.model.Board;
import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests of the board editor commands NEW, ADD and REMOVE.
 */
class EditCommandsTest {

    private GameState state;

    /**
     * Creates the fixture before each test.
     */
    @BeforeEach
    void setUp() {
        state = new GameState(Board.empty(1, 1));
    }

    /**
     * Runs a command on the state with one input line.
     *
     * @param command the command
     * @param input   the line typed by the user
     */
    private void run(Command command, String input) {
        command.apply(state, command.match(input));
    }

    /**
     * NEW, ADD and REMOVE build and change the edited board.
     */
    @Test
    void newAddAndRemoveEditTheBoard() {
        run(new NewBoardCommand(), "NEW 2 4");
        run(new AddVehicleCommand(), "ADD A a1 H 2");
        run(new AddVehicleCommand(), "add c d1 v 2");
        assertEquals(List.of("AA.c", "...c"), state.getBoard().toLines());
        run(new RemoveVehicleCommand(), "REMOVE c");
        assertEquals(List.of("AA..", "...."), state.getBoard().toLines());
    }

    /**
     * A vehicle that does not fit is rejected and the board stays the same.
     */
    @Test
    void addRejectsVehicleOutsideTheBoard() {
        run(new NewBoardCommand(), "NEW 2 4");
        assertThrows(IllegalArgumentException.class, () -> run(new AddVehicleCommand(), "ADD A c1 H 3"));
        assertEquals(Board.empty(2, 4), state.getBoard());
    }

    /**
     * Sizes and lengths have at most two digits, so a huge number cannot exhaust the memory.
     */
    @Test
    void hugeNumbersAreNotAccepted() {
        assertNull(new NewBoardCommand().match("NEW 100 12"));
        assertNull(new AddVehicleCommand().match("ADD c a1 H 2000000000"));
        assertFalse(new NewBoardCommand().isApplicableInPhase(GamePhase.PLAYING));
    }
}
