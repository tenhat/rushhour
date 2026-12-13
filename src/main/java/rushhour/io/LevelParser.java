package rushhour.io;

import rushhour.model.Board;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Vehicle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads boards from the text format: one line per row, '.' for a free cell,
 * and the vehicle id (a letter) on every cell the vehicle covers.
 */
public class LevelParser {

    /** The hardcoded 6 x 12 default level, used when no valid level file is given. */
    public static final List<String> DEFAULT_LEVEL = List.of(
            "cc..d..f..gg",
            "....d..f....",
            "AA.hd..f.i..",
            "...h..j..iBB",
            "k..h..j.lll.",
            "k.mm........");

    /**
     * Returns the default board.
     *
     * @return the board of {@link #DEFAULT_LEVEL}
     */
    public Board defaultBoard() {
        return parse(DEFAULT_LEVEL);
    }

    /**
     * Reads a level file.
     *
     * @param file the path of the .txt level
     * @return the board in the file
     * @throws IOException              if the file cannot be read
     * @throws IllegalArgumentException if the content is not a valid board
     */
    public Board read(Path file) throws IOException {
        return parse(Files.readAllLines(file).stream().filter(line -> !line.isBlank()).toList());
    }

    /**
     * Builds a board from its rows.
     *
     * @param lines the rows, all of the same length
     * @return the board
     * @throws IllegalArgumentException if the rows are uneven or a vehicle is not a straight line
     */
    public Board parse(List<String> lines) {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("The level is empty");
        }
        int cols = lines.get(0).length();
        Map<Character, List<Position>> cellsById = new LinkedHashMap<>();
        for (int row = 0; row < lines.size(); row++) {
            String line = lines.get(row);
            if (line.length() != cols) {
                throw new IllegalArgumentException("Row " + (row + 1) + " has a different length");
            }
            for (int col = 0; col < cols; col++) {
                char ch = line.charAt(col);
                if (ch != '.') {
                    cellsById.computeIfAbsent(ch, k -> new ArrayList<>()).add(new Position(row, col));
                }
            }
        }
        List<Vehicle> vehicles = new ArrayList<>();
        cellsById.forEach((id, cells) -> vehicles.add(toVehicle(id, cells)));
        return new Board(lines.size(), cols, vehicles);
    }

    /**
     * Turns the cells marked with one id into a vehicle.
     *
     * @param id    the vehicle id
     * @param cells the cells in reading order
     * @return the vehicle
     * @throws IllegalArgumentException if the cells do not form one straight line of length 2 or more
     */
    private Vehicle toVehicle(char id, List<Position> cells) {
        if (cells.size() < 2) {
            throw new IllegalArgumentException("Vehicle " + id + " must cover at least 2 cells");
        }
        Orientation orientation = cells.get(0).row() == cells.get(1).row()
                ? Orientation.HORIZONTAL : Orientation.VERTICAL;
        Vehicle vehicle = new Vehicle(id, cells.get(0), orientation, cells.size());
        if (!vehicle.cells().equals(cells)) {
            throw new IllegalArgumentException("Vehicle " + id + " is not a straight line");
        }
        return vehicle;
    }
}
