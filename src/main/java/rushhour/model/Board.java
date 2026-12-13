package rushhour.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Immutable N x M board with the vehicles on it. Every change returns a new board.
 */
public final class Board {

    private static final int MAX_COLS = 26;

    private final int rows;
    private final int cols;
    private final Map<Character, Vehicle> vehicles;

    /**
     * Creates a board and checks that every vehicle fits and no two vehicles overlap.
     *
     * @param rows     number of rows, N
     * @param cols     number of columns, M (at most 26, one letter each)
     * @param vehicles the vehicles on the board
     * @throws IllegalArgumentException if the size is invalid or a vehicle does not fit
     */
    public Board(int rows, int cols, Collection<Vehicle> vehicles) {
        if (rows < 1 || cols < 1 || cols > MAX_COLS) {
            throw new IllegalArgumentException("Board size must be at least 1x1 with at most 26 columns");
        }
        this.rows = rows;
        this.cols = cols;
        Map<Character, Vehicle> map = new TreeMap<>();
        for (Vehicle vehicle : vehicles) {
            if (map.containsKey(vehicle.id())) {
                throw new IllegalArgumentException("Vehicle " + vehicle.id() + " already exists");
            }
            for (Position cell : vehicle.cells()) {
                if (!isInside(cell)) {
                    throw new IllegalArgumentException("Vehicle " + vehicle.id() + " is outside the board at " + cell);
                }
                for (Vehicle other : map.values()) {
                    if (other.cells().contains(cell)) {
                        throw new IllegalArgumentException("Vehicle " + vehicle.id() + " overlaps " + other.id() + " at " + cell);
                    }
                }
            }
            map.put(vehicle.id(), vehicle);
        }
        this.vehicles = Collections.unmodifiableMap(map);
    }

    /**
     * Creates an empty board.
     *
     * @param rows number of rows
     * @param cols number of columns
     * @return a board without vehicles
     */
    public static Board empty(int rows, int cols) {
        return new Board(rows, cols, List.of());
    }

    /**
     * Returns the number of rows.
     *
     * @return N
     */
    public int getRows() {
        return rows;
    }

    /**
     * Returns the number of columns.
     *
     * @return M
     */
    public int getCols() {
        return cols;
    }

    /**
     * Returns the vehicles ordered by id.
     *
     * @return an unmodifiable list of the vehicles
     */
    public List<Vehicle> getVehicles() {
        return List.copyOf(vehicles.values());
    }

    /**
     * Looks up a vehicle by id.
     *
     * @param id the vehicle id
     * @return the vehicle, or empty if there is none with this id
     */
    public Optional<Vehicle> getVehicle(char id) {
        return Optional.ofNullable(vehicles.get(id));
    }

    /**
     * Checks whether a cell is on the board.
     *
     * @param cell the cell to check
     * @return true if the cell is inside the grid
     */
    public boolean isInside(Position cell) {
        return cell.row() >= 0 && cell.row() < rows && cell.col() >= 0 && cell.col() < cols;
    }

    /**
     * Finds the vehicle covering a cell.
     *
     * @param cell the cell
     * @return the vehicle on the cell, or empty if the cell is free
     */
    public Optional<Vehicle> vehicleAt(Position cell) {
        return vehicles.values().stream().filter(v -> v.cells().contains(cell)).findFirst();
    }

    /**
     * Checks whether a cell is inside the board and not covered by a vehicle.
     *
     * @param cell the cell
     * @return true if a vehicle may slide onto the cell
     */
    public boolean isFree(Position cell) {
        return isInside(cell) && vehicleAt(cell).isEmpty();
    }

    /**
     * Returns a new board with one more vehicle.
     *
     * @param vehicle the vehicle to add
     * @return the new board
     * @throws IllegalArgumentException if the vehicle does not fit
     */
    public Board withVehicle(Vehicle vehicle) {
        List<Vehicle> list = new ArrayList<>(vehicles.values());
        list.add(vehicle);
        return new Board(rows, cols, list);
    }

    /**
     * Returns a new board without the given vehicle.
     *
     * @param id the id of the vehicle to remove
     * @return the new board
     * @throws IllegalArgumentException if there is no such vehicle
     */
    public Board withoutVehicle(char id) {
        if (!vehicles.containsKey(id)) {
            throw new IllegalArgumentException("No vehicle " + id + " on the board");
        }
        return new Board(rows, cols, vehicles.values().stream().filter(v -> v.id() != id).toList());
    }

    /**
     * Returns the board as rows of characters: the vehicle id or '.' for a free cell.
     * This is the format of the level files and of the database.
     *
     * @return one string per row
     */
    public List<String> toLines() {
        char[][] grid = new char[rows][cols];
        for (char[] line : grid) {
            Arrays.fill(line, '.');
        }
        for (Vehicle vehicle : vehicles.values()) {
            for (Position cell : vehicle.cells()) {
                grid[cell.row()][cell.col()] = vehicle.id();
            }
        }
        return Arrays.stream(grid).map(String::new).toList();
    }

    /**
     * Draws the board with column letters and row numbers for the terminal.
     *
     * @return the printable board
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("    ");
        for (int c = 0; c < cols; c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append('\n');
        List<String> lines = toLines();
        for (int r = 0; r < rows; r++) {
            sb.append(String.format("%2d  ", r + 1));
            for (char ch : lines.get(r).toCharArray()) {
                sb.append(ch).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    /**
     * Two boards are equal if they have the same size and the same vehicles.
     *
     * @param o the other object
     * @return true if equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Board other)) {
            return false;
        }
        return rows == other.rows && cols == other.cols && vehicles.equals(other.vehicles);
    }

    /**
     * Hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(rows, cols, vehicles);
    }
}
