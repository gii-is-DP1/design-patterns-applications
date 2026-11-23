package es.us.dp1.teachers.chess.match;

import java.util.List;

import org.jpatterns.gof.FlyweightPattern;

import es.us.dp1.teachers.chess.exceptions.IllegalMoveException;

/**
 * Intrinsic state, shared by all the pieces with the same type and color: it is
 * immutable. The extrinsic state (board and coordinates) is received as parameters.
 */
@FlyweightPattern.Flyweight
public final class PieceFlyweight {

    private static final List<int[]> STRAIGHT = List.of(new int[]{1, 0}, new int[]{-1, 0}, new int[]{0, 1}, new int[]{0, -1});
    private static final List<int[]> DIAGONAL = List.of(new int[]{1, 1}, new int[]{1, -1}, new int[]{-1, 1}, new int[]{-1, -1});
    private static final List<int[]> ALL = List.of(new int[]{1, 0}, new int[]{-1, 0}, new int[]{0, 1}, new int[]{0, -1},
            new int[]{1, 1}, new int[]{1, -1}, new int[]{-1, 1}, new int[]{-1, -1});
    private static final List<int[]> KNIGHT = List.of(new int[]{1, 2}, new int[]{2, 1}, new int[]{-1, 2}, new int[]{-2, 1},
            new int[]{1, -2}, new int[]{2, -1}, new int[]{-1, -2}, new int[]{-2, -1});

    private final PieceType type;
    private final PieceColor color;
    private final List<int[]> directions;
    private final boolean sliding;

    PieceFlyweight(PieceType type, PieceColor color) {
        this.type = type;
        this.color = color;
        this.sliding = type == PieceType.QUEEN || type == PieceType.ROOK || type == PieceType.BISHOP;
        this.directions = switch (type) {
            case ROOK -> STRAIGHT;
            case BISHOP -> DIAGONAL;
            case QUEEN, KING -> ALL;
            case KNIGHT -> KNIGHT;
            case PAWN -> List.of();
        };
    }

    public PieceType getType() {
        return type;
    }

    public PieceColor getColor() {
        return color;
    }

    public void validateMove(ChessBoard board, int fromX, int fromY, int toX, int toY) {
        boolean valid = type == PieceType.PAWN
                ? isValidPawnMove(board, fromX, fromY, toX, toY)
                : directions.stream().anyMatch(d -> reaches(board, d, fromX, fromY, toX, toY));
        if (!valid)
            throw new IllegalMoveException("Invalid " + type.getName().toLowerCase() + " move");
    }

    private boolean reaches(ChessBoard board, int[] direction, int fromX, int fromY, int toX, int toY) {
        int x = fromX + direction[0];
        int y = fromY + direction[1];
        while (x >= 1 && x <= 8 && y >= 1 && y <= 8) {
            if (x == toX && y == toY)
                return true;
            if (!sliding || board.getPieceAt(x, y) != null)
                return false;
            x += direction[0];
            y += direction[1];
        }
        return false;
    }

    private boolean isValidPawnMove(ChessBoard board, int fromX, int fromY, int toX, int toY) {
        int forward = color == PieceColor.WHITE ? 1 : -1;
        int startRow = color == PieceColor.WHITE ? 2 : 7;
        Piece destination = board.getPieceAt(toX, toY);
        if (toX == fromX && toY == fromY + forward)
            return destination == null;
        if (toX == fromX && fromY == startRow && toY == fromY + 2 * forward)
            return destination == null && board.getPieceAt(fromX, fromY + forward) == null;
        return Math.abs(toX - fromX) == 1 && toY == fromY + forward
                && destination != null && destination.getColor() != color;
    }
}
