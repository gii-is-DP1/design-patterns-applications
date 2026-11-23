package es.us.dp1.teachers.chess.match;

import static es.us.dp1.teachers.chess.match.BoardFixture.emptyBoard;
import static es.us.dp1.teachers.chess.match.BoardFixture.put;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import es.us.dp1.teachers.chess.exceptions.IllegalMoveException;

class CompositeCommandTests {

    @Test
    void kingSideCastlingMovesBothPiecesAndUndoesAsOneCommand() {
        ChessBoard board = emptyBoard();
        Piece king = put(board, PieceColor.WHITE, PieceType.KING, 5, 1);
        Piece rook = put(board, PieceColor.WHITE, PieceType.ROOK, 8, 1);

        Command castling = board.createCommandForMove(king, 5, 1, 7, 1);
        assertInstanceOf(CompositeCommand.class, castling);

        castling.execute();
        assertSame(king, board.getPieceAt(7, 1));
        assertSame(rook, board.getPieceAt(6, 1));

        castling.undo();
        assertSame(king, board.getPieceAt(5, 1));
        assertSame(rook, board.getPieceAt(8, 1));
    }

    @Test
    void queenSideCastlingPlacesTheRookNextToTheKing() {
        ChessBoard board = emptyBoard();
        Piece king = put(board, PieceColor.BLACK, PieceType.KING, 5, 8);
        Piece rook = put(board, PieceColor.BLACK, PieceType.ROOK, 1, 8);

        board.createCommandForMove(king, 5, 8, 3, 8).execute();
        assertSame(king, board.getPieceAt(3, 8));
        assertSame(rook, board.getPieceAt(4, 8));
    }

    @Test
    void castlingIsRejectedWhenThereIsAPieceInBetween() {
        ChessBoard board = emptyBoard();
        Piece king = put(board, PieceColor.WHITE, PieceType.KING, 5, 1);
        put(board, PieceColor.WHITE, PieceType.ROOK, 8, 1);
        put(board, PieceColor.WHITE, PieceType.BISHOP, 6, 1);

        assertThrows(IllegalMoveException.class, () -> board.createCommandForMove(king, 5, 1, 7, 1));
    }
}
