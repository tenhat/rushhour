package rushhour.businesslogic;

import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.Player;
import rushhour.model.Position;
import rushhour.model.Vehicle;

import java.util.ArrayList;
import java.util.List;

/**
 * The rules of two-player Rush Hour: legal slides, exits, winning and the one-turn state space.
 */
public class GameRules {

    /**
     * Checks that a board can be played: both hero cars are on it and lie along their exit axis.
     *
     * @param board the board to check
     * @throws IllegalArgumentException with the reason if the board cannot be played
     */
    public void checkPlayable(Board board) {
        for (Player player : Player.values()) {
            Vehicle hero = board.getVehicle(player.getHeroId())
                    .orElseThrow(() -> new IllegalArgumentException("Hero car " + player.getHeroId() + " is missing"));
            if (hero.orientation() != player.getExitDirection().getOrientation()) {
                throw new IllegalArgumentException("Hero car " + hero.id() + " must be "
                        + player.getExitDirection().getOrientation() + " to reach its exit");
            }
        }
    }

    /**
     * Applies a move of a player. A vehicle slides over free cells only. It may leave the board
     * only if it is the player's own hero car moving towards its exit; then it is removed.
     *
     * @param board  the board before the move
     * @param move   the move
     * @param player the player making the move
     * @return the board after the move
     * @throws IllegalArgumentException if the move is not legal
     */
    public Board apply(Board board, Move move, Player player) {
        Vehicle vehicle = board.getVehicle(move.vehicleId())
                .orElseThrow(() -> new IllegalArgumentException("No vehicle " + move.vehicleId() + " on the board"));
        if (move.direction().getOrientation() != vehicle.orientation()) {
            throw new IllegalArgumentException("Vehicle " + vehicle.id() + " is " + vehicle.orientation()
                    + ", it cannot move " + move.direction());
        }
        if (move.distance() < 1) {
            throw new IllegalArgumentException("Distance must be at least 1");
        }
        Position front = vehicle.front(move.direction());
        for (int step = 1; step <= move.distance(); step++) {
            Position cell = front.shifted(move.direction(), step);
            if (!board.isInside(cell)) {
                if (isOwnExit(vehicle, move.direction(), player)) {
                    return board.withoutVehicle(vehicle.id());
                }
                throw new IllegalArgumentException("Vehicle " + vehicle.id() + " cannot leave the board");
            }
            if (!board.isFree(cell)) {
                throw new IllegalArgumentException("Vehicle " + vehicle.id() + " is blocked at " + cell);
            }
        }
        return board.withoutVehicle(vehicle.id()).withVehicle(vehicle.movedBy(move.direction(), move.distance()));
    }

    /**
     * Lists every legal move of a player. A slide through the exit appears once, with the
     * smallest distance that takes the hero car out.
     *
     * @param board  the current board
     * @param player the player on move
     * @return the legal moves
     */
    public List<Move> legalMoves(Board board, Player player) {
        List<Move> moves = new ArrayList<>();
        for (Vehicle vehicle : board.getVehicles()) {
            for (Direction direction : Direction.values()) {
                if (direction.getOrientation() != vehicle.orientation()) {
                    continue;
                }
                Position front = vehicle.front(direction);
                int step = 1;
                while (board.isFree(front.shifted(direction, step))) {
                    moves.add(new Move(vehicle.id(), direction, step));
                    step++;
                }
                if (!board.isInside(front.shifted(direction, step)) && isOwnExit(vehicle, direction, player)) {
                    moves.add(new Move(vehicle.id(), direction, step));
                }
            }
        }
        return moves;
    }

    /**
     * Generates the state space of one turn: every board the player can reach with one move.
     *
     * @param board  the current board
     * @param player the player on move
     * @return the reachable boards, one per legal move
     */
    public List<Board> nextStates(Board board, Player player) {
        return legalMoves(board, player).stream().map(move -> apply(board, move, player)).toList();
    }

    /**
     * Tells whether a player has won, that is, the player's hero car has left the board.
     *
     * @param board  the current board
     * @param player the player
     * @return true if the hero car is no longer on the board
     */
    public boolean hasWon(Board board, Player player) {
        return board.getVehicle(player.getHeroId()).isEmpty();
    }

    /**
     * Tells whether a slide goes through the player's own exit.
     *
     * @param vehicle   the sliding vehicle
     * @param direction the direction of the slide
     * @param player    the player making the move
     * @return true if the vehicle is the player's hero car and moves towards its exit
     */
    private boolean isOwnExit(Vehicle vehicle, Direction direction, Player player) {
        return vehicle.id() == player.getHeroId() && direction == player.getExitDirection();
    }
}
