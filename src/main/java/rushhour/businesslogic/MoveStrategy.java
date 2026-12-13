package rushhour.businesslogic;

import rushhour.model.Board;

import java.util.List;

/**
 * Strategy of the machine player: chooses the next state from the one-turn state space.
 */
public interface MoveStrategy {

    /**
     * Chooses one of the reachable states.
     *
     * @param states the boards reachable in one turn, not empty
     * @return the chosen board
     */
    Board choose(List<Board> states);
}
