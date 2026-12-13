package rushhour.businesslogic;

import rushhour.model.Board;

import java.util.List;
import java.util.Random;

/**
 * Chooses a reachable state randomly with uniform probability.
 */
public class RandomMoveStrategy implements MoveStrategy {

    private final Random random;

    /**
     * Creates the strategy.
     *
     * @param random the random generator (a seeded one makes tests repeatable)
     */
    public RandomMoveStrategy(Random random) {
        this.random = random;
    }

    /**
     * Picks one state uniformly at random.
     *
     * @param states the boards reachable in one turn, not empty
     * @return one of them
     */
    @Override
    public Board choose(List<Board> states) {
        return states.get(random.nextInt(states.size()));
    }
}
