package rushhour.businesslogic;

import rushhour.model.Board;
import rushhour.model.Player;

import java.util.List;
import java.util.Optional;

/**
 * The machine opponent: generates the one-turn state space and lets its strategy choose.
 */
public class MachinePlayer {

    private final GameRules rules;
    private final MoveStrategy strategy;

    /**
     * Creates the machine player.
     *
     * @param rules    the game rules
     * @param strategy how to choose among the reachable states
     */
    public MachinePlayer(GameRules rules, MoveStrategy strategy) {
        this.rules = rules;
        this.strategy = strategy;
    }

    /**
     * Makes the machine's turn.
     *
     * @param board the board before the turn
     * @return the board after the turn, or empty if the machine cannot move
     */
    public Optional<Board> play(Board board) {
        List<Board> states = rules.nextStates(board, Player.MACHINE);
        return states.isEmpty() ? Optional.empty() : Optional.of(strategy.choose(states));
    }
}
