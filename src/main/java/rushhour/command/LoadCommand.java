package rushhour.command;

import rushhour.db.BoardRepository;
import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.sql.SQLException;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;

/**
 * LOAD &lt;name&gt;: loads a saved board from the database.
 */
public class LoadCommand extends Command {

    private static final Logger LOGGER = Logger.getLogger(LoadCommand.class.getName());

    private final BoardRepository repository;

    /**
     * Creates the command.
     *
     * @param repository the board repository
     */
    public LoadCommand(BoardRepository repository) {
        super("LOAD <name>", "LOAD\\s+(\\S+)", Set.of(GamePhase.EDIT));
        this.repository = repository;
    }

    /**
     * Replaces the board with the saved one. A database error is logged and reported to the user.
     *
     * @param state   the game state
     * @param matcher the matched input
     * @throws IllegalArgumentException if there is no board with that name
     */
    @Override
    public void apply(GameState state, Matcher matcher) {
        String name = matcher.group(1);
        try {
            state.setBoard(repository.load(name)
                    .orElseThrow(() -> new IllegalArgumentException("No saved board " + name)));
            System.out.println(state.getBoard());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Loading the board " + name + " failed", e);
            System.out.println("Loading failed, see the log file.");
        }
    }
}
