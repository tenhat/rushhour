package rushhour.command;

import rushhour.businesslogic.GameRules;
import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.Set;
import java.util.logging.Logger;
import java.util.regex.Matcher;

/**
 * PLAY: starts a game on the edited board. The human player moves first.
 */
public class PlayCommand extends Command {

    private static final Logger LOGGER = Logger.getLogger(PlayCommand.class.getName());

    private final GameRules rules;

    /**
     * Creates the command.
     *
     * @param rules the game rules
     */
    public PlayCommand(GameRules rules) {
        super("PLAY", "PLAY", Set.of(GamePhase.EDIT));
        this.rules = rules;
    }

    /**
     * Checks the board and switches to the PLAYING phase.
     *
     * @param state   the game state
     * @param matcher the matched input
     * @throws IllegalArgumentException if the board cannot be played
     */
    @Override
    public void apply(GameState state, Matcher matcher) {
        rules.checkPlayable(state.getBoard());
        state.setEditedBoard(state.getBoard());
        state.setPhase(GamePhase.PLAYING);
        LOGGER.info("Game started on board:\n" + state.getBoard());
        System.out.println("You drive A to the right edge, the machine drives B to the left edge. You start.");
        System.out.println(state.getBoard());
    }
}
