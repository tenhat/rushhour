package rushhour.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Immutable vehicle: a straight line of cells with a fixed orientation.
 *
 * @param id          the letter shown on the board
 * @param start       the top-left cell of the vehicle
 * @param orientation the axis the vehicle can slide along
 * @param length      the number of cells it covers
 */
public record Vehicle(char id, Position start, Orientation orientation, int length) {

    /**
     * Validates the components.
     *
     * @throws IllegalArgumentException if the id is not a letter, a component is missing
     *                                  or the length is smaller than 2
     */
    public Vehicle {
        if (!Character.isLetter(id)) {
            throw new IllegalArgumentException("Vehicle id must be a letter: " + id);
        }
        if (start == null || orientation == null) {
            throw new IllegalArgumentException("Vehicle needs a start cell and an orientation");
        }
        if (length < 2) {
            throw new IllegalArgumentException("Vehicle length must be at least 2: " + length);
        }
    }

    /**
     * Lists the cells the vehicle covers, from the start cell on.
     *
     * @return the covered cells
     */
    public List<Position> cells() {
        Direction step = orientation == Orientation.HORIZONTAL ? Direction.RIGHT : Direction.DOWN;
        List<Position> cells = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            cells.add(start.shifted(step, i));
        }
        return cells;
    }

    /**
     * Returns the last cell of the vehicle in the given direction.
     *
     * @param direction a direction along the vehicle's axis
     * @return the leading cell when moving that way
     */
    public Position front(Direction direction) {
        List<Position> cells = cells();
        return direction == Direction.RIGHT || direction == Direction.DOWN ? cells.get(length - 1) : cells.get(0);
    }

    /**
     * Returns this vehicle slid by some cells.
     *
     * @param direction the direction of the slide
     * @param distance  the number of cells
     * @return the moved vehicle
     */
    public Vehicle movedBy(Direction direction, int distance) {
        return new Vehicle(id, start.shifted(direction, distance), orientation, length);
    }
}
