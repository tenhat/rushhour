package rushhour.model;

/**
 * Mutable state of the running application, changed by the commands.
 */
public class GameState {

    private Board board;
    private Board editedBoard;
    private GamePhase phase = GamePhase.EDIT;
    private boolean exitRequested;

    /**
     * Creates the state in the EDIT phase.
     *
     * @param board the starting board
     */
    public GameState(Board board) {
        this.board = board;
        this.editedBoard = board;
    }

    /**
     * Returns the current board.
     *
     * @return the board shown to the user
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Replaces the current board.
     *
     * @param board the new board
     */
    public void setBoard(Board board) {
        this.board = board;
    }

    /**
     * Returns the board as it was when the game started.
     *
     * @return the edited board
     */
    public Board getEditedBoard() {
        return editedBoard;
    }

    /**
     * Remembers the edited board before a game starts.
     *
     * @param editedBoard the board to return to after the game
     */
    public void setEditedBoard(Board editedBoard) {
        this.editedBoard = editedBoard;
    }

    /**
     * Returns the current phase.
     *
     * @return EDIT or PLAYING
     */
    public GamePhase getPhase() {
        return phase;
    }

    /**
     * Changes the phase.
     *
     * @param phase the new phase
     */
    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    /**
     * Tells whether the user asked to quit.
     *
     * @return true after the EXIT command
     */
    public boolean isExitRequested() {
        return exitRequested;
    }

    /**
     * Sets whether the application should stop.
     *
     * @param exitRequested true to stop after the current command
     */
    public void setExitRequested(boolean exitRequested) {
        this.exitRequested = exitRequested;
    }
}
