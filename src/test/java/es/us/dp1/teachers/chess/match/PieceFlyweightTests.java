package es.us.dp1.teachers.chess.match;

import static es.us.dp1.teachers.chess.match.BoardFixture.emptyBoard;
import static es.us.dp1.teachers.chess.match.BoardFixture.put;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import es.us.dp1.teachers.chess.exceptions.IllegalMoveException;
import es.us.dp1.teachers.chess.match.builder.StandardChessMatchBuilder;

class PieceFlyweightTests {

    @Test
    void piecesOfTheSameTypeAndColorShareTheFlyweight() {
        ChessBoard board = emptyBoard();
        Piece a = put(board, PieceColor.WHITE, PieceType.PAWN, 1, 2);
        Piece b = put(board, PieceColor.WHITE, PieceType.PAWN, 2, 2);
        Piece c = put(board, PieceColor.BLACK, PieceType.PAWN, 1, 7);
        assertSame(a.getFlyweight(), b.getFlyweight());
        assertNotSame(a.getFlyweight(), c.getFlyweight());
    }

    @Test
    void twoFullMatchesUseOnlyTwelveFlyweights() {
        List<Piece> pieces = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            ChessMatch match = new ChessMatch();
            new StandardChessMatchBuilder().initializeMatch(match);
            pieces.addAll(match.getBoard().getPieces());
        }
        Set<PieceFlyweight> distinct = Collections.newSetFromMap(new IdentityHashMap<>());
        pieces.forEach(piece -> distinct.add(piece.getFlyweight()));
        assertEquals(64, pieces.size());
        assertEquals(12, distinct.size());
    }

    @Test
    void slidingPiecesCannotJump() {
        ChessBoard board = emptyBoard();
        Piece rook = put(board, PieceColor.WHITE, PieceType.ROOK, 1, 1);
        put(board, PieceColor.WHITE, PieceType.PAWN, 1, 2);
        assertThrows(IllegalMoveException.class, () -> board.createCommandForMove(rook, 1, 1, 1, 5));
    }

    @Test
    void knightsCanJump() {
        ChessBoard board = emptyBoard();
        Piece knight = put(board, PieceColor.WHITE, PieceType.KNIGHT, 2, 1);
        put(board, PieceColor.WHITE, PieceType.PAWN, 2, 2);
        assertDoesNotThrow(() -> board.createCommandForMove(knight, 2, 1, 3, 3));
    }

    @Test
    void pawnsMoveForwardAndCaptureDiagonally() {
        ChessBoard board = emptyBoard();
        Piece pawn = put(board, PieceColor.WHITE, PieceType.PAWN, 4, 2);
        assertDoesNotThrow(() -> board.createCommandForMove(pawn, 4, 2, 4, 4));
        assertThrows(IllegalMoveException.class, () -> board.createCommandForMove(pawn, 4, 2, 5, 3));
        put(board, PieceColor.BLACK, PieceType.KNIGHT, 5, 3);
        assertDoesNotThrow(() -> board.createCommandForMove(pawn, 4, 2, 5, 3));
    }

    @Test
    void aPromotedPawnMovesAsAQueen() {
        ChessBoard board = emptyBoard();
        Piece pawn = put(board, PieceColor.WHITE, PieceType.PAWN, 1, 7);
        board.createCommandForMove(pawn, 1, 7, 1, 8).execute();
        assertDoesNotThrow(() -> board.createCommandForMove(pawn, 1, 8, 8, 1));
    }
}
