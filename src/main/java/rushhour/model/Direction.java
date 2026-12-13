package rushhour.model;

/**
 * A sliding direction. Every direction belongs to one orientation.
 */
public enum Direction {
    LEFT(0, -1, Orientation.HORIZONTAL),
    RIGHT(0, 1, Orientation.HORIZONTAL),
    UP(-1, 0, Orientation.VERTICAL),
    DOWN(1, 0, Orientation.VERTICAL);

    private final int rowStep;
    private final int colStep;
    private final Orientation orientation;

    /**
     * Creates a direction.
     *
     * @param rowStep     row change of one step
     * @param colStep     column change of one step
     * @param orientation the axis of this direction
     */
    Direction(int rowStep, int colStep, Orientation orientation) {
        this.rowStep = rowStep;
        this.colStep = colStep;
        this.orientation = orientation;
    }

    /**
     * Returns the row change of one step.
     *
     * @return -1, 0 or 1
     */
    public int getRowStep() {
        return rowStep;
    }

    /**
     * Returns the column change of one step.
     *
     * @return -1, 0 or 1
     */
    public int getColStep() {
        return colStep;
    }

    /**
     * Returns the axis of this direction.
     *
     * @return the orientation a vehicle needs to move this way
     */
    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * Parses a direction from user input: the full name or its first letter.
     *
     * @param text for example "RIGHT" or "r"
     * @return the matching direction
     * @throws IllegalArgumentException if the text names no direction
     */
    public static Direction fromString(String text) {
        String upper = text.toUpperCase();
        for (Direction direction : values()) {
            if (direction.name().equals(upper) || direction.name().substring(0, 1).equals(upper)) {
                return direction;
            }
        }
        throw new IllegalArgumentException("Unknown direction: " + text);
    }
}
