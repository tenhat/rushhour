package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.EnumSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A user command (Command design pattern). Each command knows its syntax, the phases in which
 * it is allowed, and how it changes the game state.
 */
public abstract class Command {

    private final String name;
    private final Pattern pattern;
    private final Set<GamePhase> allowedPhases;

    /**
     * Creates a command.
     *
     * @param name          the name with the syntax, shown to the user
     * @param regex         the pattern of the input line, with groups for the arguments
     * @param allowedPhases the phases in which the command can run
     */
    protected Command(String name, String regex, Set<GamePhase> allowedPhases) {
        this.name = name;
        this.pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        this.allowedPhases = EnumSet.copyOf(allowedPhases);
    }

    /**
     * Matches an input line against the syntax of this command.
     *
     * @param input the line typed by the user
     * @return the matcher with the arguments, or null if the line is not this command
     */
    public Matcher match(String input) {
        Matcher matcher = pattern.matcher(input.trim());
        return matcher.matches() ? matcher : null;
    }

    /**
     * Tells whether the command can run in a phase.
     *
     * @param phase the current phase
     * @return true if allowed
     */
    public boolean isApplicableInPhase(GamePhase phase) {
        return allowedPhases.contains(phase);
    }

    /**
     * Returns the name of the command with its syntax.
     *
     * @return for example {@code "MOVE <id> <L|R|U|D> <distance>"}
     */
    public String getName() {
        return name;
    }

    /**
     * Runs the command.
     *
     * @param state   the game state to change
     * @param matcher the matched input with the arguments
     * @throws IllegalArgumentException if the arguments are not valid
     */
    public abstract void apply(GameState state, Matcher matcher);
}
