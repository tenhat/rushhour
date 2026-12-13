package rushhour.model;

/**
 * The two sides. Each side owns a hero car and an exit on the edge of the board.
 */
public enum Player {
    HUMAN('A', Direction.RIGHT),
    MACHINE('B', Direction.LEFT);

    private final char heroId;
    private final Direction exitDirection;

    /**
     * Creates a side.
     *
     * @param heroId        the id of the side's hero car
     * @param exitDirection the direction in which the hero car leaves the board
     */
    Player(char heroId, Direction exitDirection) {
        this.heroId = heroId;
        this.exitDirection = exitDirection;
    }

    /**
     * Returns the id of this side's hero car.
     *
     * @return 'A' for the human, 'B' for the machine
     */
    public char getHeroId() {
        return heroId;
    }

    /**
     * Returns the direction of this side's exit.
     *
     * @return RIGHT for the human (right edge), LEFT for the machine (left edge)
     */
    public Direction getExitDirection() {
        return exitDirection;
    }
}
