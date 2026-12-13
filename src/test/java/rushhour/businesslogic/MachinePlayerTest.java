package rushhour.businesslogic;

import org.junit.jupiter.api.Test;
import rushhour.io.LevelParser;
import rushhour.model.Board;
import rushhour.model.Player;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of the machine opponent and its uniform random choice.
 */
class MachinePlayerTest {

    private final LevelParser parser = new LevelParser();
    private final GameRules rules = new GameRules();

    /**
     * The machine plays the board its strategy chooses from the state space.
     */
    @Test
    void machinePlaysTheStateChosenByItsStrategy() {
        Board board = parser.defaultBoard();
        MachinePlayer machine = new MachinePlayer(rules, states -> states.get(0));
        assertEquals(Optional.of(rules.nextStates(board, Player.MACHINE).get(0)), machine.play(board));
    }

    /**
     * The machine reports that it cannot move when the state space is empty.
     */
    @Test
    void machineCannotMoveOnFullRow() {
        MachinePlayer machine = new MachinePlayer(rules, new RandomMoveStrategy(new Random(1)));
        assertTrue(machine.play(parser.parse(List.of("AABB"))).isEmpty());
    }

    /**
     * The random strategy always returns one of the reachable boards.
     */
    @Test
    void randomStrategyReturnsOneOfTheStates() {
        Board board = parser.defaultBoard();
        List<Board> states = rules.nextStates(board, Player.MACHINE);
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(42));
        for (int i = 0; i < 20; i++) {
            assertTrue(states.contains(strategy.choose(states)));
        }
    }

    /**
     * The random strategy returns the board at the index drawn from the random generator.
     */
    @Test
    void randomStrategyUsesTheRandomIndex() {
        List<Board> states = List.of(Board.empty(1, 1), Board.empty(2, 2), Board.empty(3, 3));
        Random fixed = new Random() {
            /**
             * Always draws the last index, as a hand-written test double.
             *
             * @param bound the exclusive upper bound
             * @return 2
             */
            @Override
            public int nextInt(int bound) {
                return 2;
            }
        };
        assertEquals(Board.empty(3, 3), new RandomMoveStrategy(fixed).choose(states));
    }
}
