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
 * SAVE &lt;name&gt;: saves the edited board into the database.
 */
public class SaveCommand extends Command {

    private static final Logger LOGGER = Logger.getLogger(SaveCommand.class.getName());

    private final BoardRepository repository;

    /**
     * Creates the command.
     *
     * @param repository the board repository
     */
    public SaveCommand(BoardRepository repository) {
        super("SAVE <name>", "SAVE\\s+(\\S+)", Set.of(GamePhase.EDIT));
        this.repository = repository;
    }

    /**
     * Saves the current board under the given name. A database error, for example a name that is
     * already used, is logged and reported to the user.
     *
     * @param state   the game state
     * @param matcher the matched input
     */
    @Override
    public void apply(GameState state, Matcher matcher) {
        String name = matcher.group(1);
        try {
            repository.save(name, state.getBoard());
            LOGGER.info("Board saved as " + name);
            System.out.println("Board saved as " + name);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Saving the board " + name + " failed", e);
            System.out.println("Saving failed (is the name " + name + " already used?)");
        }
    }
}
