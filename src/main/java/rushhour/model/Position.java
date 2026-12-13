package rushhour.model;

/**
 * Immutable cell coordinate, 0-based. In the user interface columns are letters (a, b, ...)
 * and rows are numbers (1, 2, ...), so the cell (row 2, col 3) is written "d3".
 *
 * @param row the row index, 0-based
 * @param col the column index, 0-based
 */
public record Position(int row, int col) {

    /**
     * Returns the position a given number of steps away.
     *
     * @param direction the direction of the steps
     * @param steps     the number of steps
     * @return the shifted position
     */
    public Position shifted(Direction direction, int steps) {
        return new Position(row + direction.getRowStep() * steps, col + direction.getColStep() * steps);
    }

    /**
     * Parses a cell name such as "d3".
     *
     * @param cell a column letter followed by a row number
     * @return the position of the cell
     * @throws IllegalArgumentException if the cell name is malformed
     */
    public static Position parse(String cell) {
        if (!cell.matches("[a-zA-Z]\\d+")) {
            throw new IllegalArgumentException("Cell must look like d3: " + cell);
        }
        int col = Character.toLowerCase(cell.charAt(0)) - 'a';
        int row = Integer.parseInt(cell.substring(1)) - 1;
        return new Position(row, col);
    }

    /**
     * Returns the cell name of this position.
     *
     * @return for example "d3"
     */
    @Override
    public String toString() {
        return (char) ('a' + col) + String.valueOf(row + 1);
    }
}
