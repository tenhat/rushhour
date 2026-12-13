package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.EnumSet;
import java.util.regex.Matcher;

/**
 * EXIT: quits the program.
 */
public class ExitCommand extends Command {

    /**
     * Creates the command.
     */
    public ExitCommand() {
        super("EXIT", "EXIT", EnumSet.allOf(GamePhase.class));
    }

    /**
     * Asks the engine to stop.
     *
     * @param state   the game state
     * @param matcher the matched input
     */
    @Override
    public void apply(GameState state, Matcher matcher) {
        state.setExitRequested(true);
    }
}
