package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.Set;
import java.util.regex.Matcher;

/**
 * REMOVE &lt;id&gt;: takes a vehicle off the board.
 */
public class RemoveVehicleCommand extends Command {

    /**
     * Creates the command.
     */
    public RemoveVehicleCommand() {
        super("REMOVE <id>", "REMOVE\\s+(\\S)", Set.of(GamePhase.EDIT));
    }

    /**
     * Removes the vehicle with the given id.
     *
     * @param state   the game state
     * @param matcher the matched input
     */
    @Override
    public void apply(GameState state, Matcher matcher) {
        state.setBoard(state.getBoard().withoutVehicle(matcher.group(1).charAt(0)));
        System.out.println(state.getBoard());
    }
}
