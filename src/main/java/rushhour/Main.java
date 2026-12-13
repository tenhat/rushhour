package rushhour;

import rushhour.businesslogic.GameRules;
import rushhour.businesslogic.MachinePlayer;
import rushhour.businesslogic.RandomMoveStrategy;
import rushhour.command.AddVehicleCommand;
import rushhour.command.Command;
import rushhour.command.ExitCommand;
import rushhour.command.LoadCommand;
import rushhour.command.MoveCommand;
import rushhour.command.NewBoardCommand;
import rushhour.command.PlayCommand;
import rushhour.command.RemoveVehicleCommand;
import rushhour.command.SaveCommand;
import rushhour.db.BoardRepository;
import rushhour.engine.GameEngine;
import rushhour.io.LevelParser;
import rushhour.model.Board;
import rushhour.model.GameState;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Random;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Entry point of the two-player Rush Hour board editor and game.
 */
public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    private static final String DB_URL = "jdbc:h2:./rushhour";
    private static final String LOG_FILE = "rushhour-games.log";

    /**
     * Starts the program.
     *
     * @param args optional path of a .txt level file; without a valid one the default board is used
     * @throws IOException  if the log file cannot be created
     * @throws SQLException if the database cannot be opened
     */
    public static void main(String[] args) throws IOException, SQLException {
        setUpLogging();
        BoardRepository repository = new BoardRepository(DB_URL);
        GameRules rules = new GameRules();
        MachinePlayer machine = new MachinePlayer(rules, new RandomMoveStrategy(new Random()));
        List<Command> commands = List.of(
                new NewBoardCommand(), new AddVehicleCommand(), new RemoveVehicleCommand(),
                new SaveCommand(repository), new LoadCommand(repository),
                new PlayCommand(rules), new MoveCommand(rules, machine), new ExitCommand());
        GameState state = new GameState(initialBoard(args, rules));
        new GameEngine(state, commands).run();
    }

    /**
     * Loads the level file given on the command line. A valid level has both hero cars on their
     * exit axis; otherwise, or without a file, the hardcoded default board is used.
     *
     * @param args  the command-line arguments
     * @param rules the game rules that check the hero cars
     * @return the starting board
     */
    private static Board initialBoard(String[] args, GameRules rules) {
        LevelParser parser = new LevelParser();
        if (args.length > 0) {
            try {
                Board board = parser.read(Path.of(args[0]));
                rules.checkPlayable(board);
                return board;
            } catch (IOException | IllegalArgumentException e) {
                LOGGER.log(Level.WARNING, "Invalid level file " + args[0] + ", using the default board", e);
                System.out.println("Invalid level file (" + e.getMessage() + "), using the default board.");
            }
        }
        return parser.defaultBoard();
    }

    /**
     * Sends the log records into the log file only, so the game screen shows just the game.
     *
     * @throws IOException if the log file cannot be created
     */
    private static void setUpLogging() throws IOException {
        Logger root = Logger.getLogger("");
        for (Handler handler : root.getHandlers()) {
            root.removeHandler(handler);
        }
        FileHandler file = new FileHandler(LOG_FILE, true);
        file.setFormatter(new SimpleFormatter());
        root.addHandler(file);
    }
}
