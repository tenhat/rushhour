package rushhour.engine;

import rushhour.command.Command;
import rushhour.model.GameState;

import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;
import java.util.regex.Matcher;

/**
 * The command loop: reads a line, finds the matching command allowed in the current phase, runs it.
 */
public class GameEngine {

    private static final Logger LOGGER = Logger.getLogger(GameEngine.class.getName());

    private final GameState state;
    private final List<Command> commands;
    private final Scanner scanner = new Scanner(System.in);

    /**
     * Creates the engine.
     *
     * @param state    the game state
     * @param commands the available commands
     */
    public GameEngine(GameState state, List<Command> commands) {
        this.state = state;
        this.commands = commands;
    }

    /**
     * Runs the loop until EXIT or the end of the input.
     */
    public void run() {
        System.out.println(state.getBoard());
        while (!state.isExitRequested() && prompt()) {
            String input = scanner.nextLine();
            runLine(input);
        }
    }

    /**
     * Prints the phase and the allowed commands.
     *
     * @return true if there is another input line
     */
    private boolean prompt() {
        System.out.println("Phase " + state.getPhase() + ", commands: " + commands.stream()
                .filter(c -> c.isApplicableInPhase(state.getPhase())).map(Command::getName).toList());
        System.out.print("> ");
        return scanner.hasNextLine();
    }

    /**
     * Runs the command matching one input line.
     *
     * @param input the line typed by the user
     */
    private void runLine(String input) {
        for (Command command : commands) {
            Matcher matcher = command.match(input);
            if (matcher != null && command.isApplicableInPhase(state.getPhase())) {
                try {
                    command.apply(state, matcher);
                } catch (IllegalArgumentException e) {
                    LOGGER.warning("Rejected command: " + input + " (" + e.getMessage() + ")");
                    System.out.println("Error: " + e.getMessage());
                }
                return;
            }
        }
        System.out.println("Unknown command or not allowed in this phase.");
    }
}
