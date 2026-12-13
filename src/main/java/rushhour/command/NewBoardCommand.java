package rushhour.command;

import rushhour.model.Board;
import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.Set;
import java.util.regex.Matcher;

/**
 * NEW &lt;rows&gt; &lt;cols&gt;: starts editing an empty board.
 */
public class NewBoardCommand extends Command {

    /**
     * Creates the command.
     */
    public NewBoardCommand() {
        super("NEW <rows> <cols>", "NEW\\s+(\\d{1,2})\\s+(\\d{1,2})", Set.of(GamePhase.EDIT));
    }

    /**
     * Replaces the board with an empty one.
     *
     * @param state   the game state
     * @param matcher the matched input
     */
    @Override
    public void apply(GameState state, Matcher matcher) {
        state.setBoard(Board.empty(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2))));
        System.out.println(state.getBoard());
    }
}
