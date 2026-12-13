package rushhour.command;

import rushhour.businesslogic.GameRules;
import rushhour.businesslogic.MachinePlayer;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.model.Move;
import rushhour.model.Player;

import java.util.Optional;
import java.util.Set;
import java.util.logging.Logger;
import java.util.regex.Matcher;

/**
 * MOVE &lt;id&gt; &lt;direction&gt; &lt;distance&gt;: the human's move, followed by the machine's answer.
 */
public class MoveCommand extends Command {

    private static final Logger LOGGER = Logger.getLogger(MoveCommand.class.getName());

    private final GameRules rules;
    private final MachinePlayer machine;

    /**
     * Creates the command.
     *
     * @param rules   the game rules
     * @param machine the machine opponent
     */
    public MoveCommand(GameRules rules, MachinePlayer machine) {
        super("MOVE <id> <L|R|U|D> <distance>", "MOVE\\s+(\\S)\\s+(LEFT|RIGHT|UP|DOWN|L|R|U|D)\\s+(\\d+)",
                Set.of(GamePhase.PLAYING));
        this.rules = rules;
        this.machine = machine;
    }

    /**
     * Makes the human's move, then the machine's move, and checks for a winner after each.
     *
     * @param state   the game state
     * @param matcher the matched input
     * @throws IllegalArgumentException if the human's move is not legal
     */
    @Override
    public void apply(GameState state, Matcher matcher) {
        Move move = new Move(matcher.group(1).charAt(0), Direction.fromString(matcher.group(2)),
                Integer.parseInt(matcher.group(3)));
        Board board = rules.apply(state.getBoard(), move, Player.HUMAN);
        LOGGER.info("Human move: " + move);
        state.setBoard(board);
        if (finishIfWon(state, Player.HUMAN)) {
            return;
        }
        Optional<Board> answer = machine.play(board);
        if (answer.isEmpty()) {
            LOGGER.info("Machine cannot move");
            System.out.println("The machine cannot move.");
        } else {
            state.setBoard(answer.get());
            LOGGER.info("Machine move, board:\n" + answer.get());
            System.out.println("Machine moved:");
            finishIfWon(state, Player.MACHINE);
        }
        System.out.println(state.getBoard());
    }

    /**
     * Ends the game if the player has won, and returns to editing the board.
     *
     * @param state  the game state
     * @param player the player who just moved
     * @return true if the game ended
     */
    private boolean finishIfWon(GameState state, Player player) {
        if (!rules.hasWon(state.getBoard(), player)) {
            return false;
        }
        LOGGER.info("Game over, winner: " + player);
        System.out.println(state.getBoard());
        System.out.println(player == Player.HUMAN ? "You win!" : "The machine wins.");
        state.setBoard(state.getEditedBoard());
        state.setPhase(GamePhase.EDIT);
        return true;
    }
}
