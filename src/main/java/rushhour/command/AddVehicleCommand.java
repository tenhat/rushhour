package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Vehicle;

import java.util.Set;
import java.util.regex.Matcher;

/**
 * ADD &lt;id&gt; &lt;cell&gt; &lt;H|V&gt; &lt;length&gt;: puts a vehicle on the board, for example ADD c d3 V 2.
 */
public class AddVehicleCommand extends Command {

    /**
     * Creates the command.
     */
    public AddVehicleCommand() {
        super("ADD <id> <cell> <H|V> <length>", "ADD\\s+(\\S)\\s+(\\S+)\\s+([HV])\\s+(\\d{1,2})", Set.of(GamePhase.EDIT));
    }

    /**
     * Adds the vehicle described by the arguments.
     *
     * @param state   the game state
     * @param matcher the matched input
     */
    @Override
    public void apply(GameState state, Matcher matcher) {
        Vehicle vehicle = new Vehicle(matcher.group(1).charAt(0), Position.parse(matcher.group(2)),
                Orientation.fromString(matcher.group(3)), Integer.parseInt(matcher.group(4)));
        state.setBoard(state.getBoard().withVehicle(vehicle));
        System.out.println(state.getBoard());
    }
}
