package rushhour.model;

/**
 * Immutable move: slide one vehicle in one direction by some cells.
 *
 * @param vehicleId the id of the vehicle to slide
 * @param direction the direction of the slide
 * @param distance  the number of cells, at least 1
 */
public record Move(char vehicleId, Direction direction, int distance) {
}
