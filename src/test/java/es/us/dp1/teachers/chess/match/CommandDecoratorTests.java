package es.us.dp1.teachers.chess.match;

import static es.us.dp1.teachers.chess.match.BoardFixture.emptyBoard;
import static es.us.dp1.teachers.chess.match.BoardFixture.put;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CommandDecoratorTests {

    @Test
    void captureRemovesThePieceAndUndoRestoresIt() {
        ChessBoard board = emptyBoard();
        Piece rook = put(board, PieceColor.WHITE, PieceType.ROOK, 1, 1);
        Piece pawn = put(board, PieceColor.BLACK, PieceType.PAWN, 1, 7);

        Command command = board.createCommandForMove(rook, 1, 1, 1, 7);
        assertInstanceOf(CaptureDecorator.class, command);

        command.execute();
        assertSame(rook, board.getPieceAt(1, 7));
        assertEquals(1, board.getPieces().size());
        assertNull(pawn.getBoard());

        command.undo();
        assertSame(rook, board.getPieceAt(1, 1));
        assertSame(pawn, board.getPieceAt(1, 7));
        assertSame(board, pawn.getBoard());
    }

    @Test
    void captureAndPromotionCanBeCombinedWithoutANewClass() {
        ChessBoard board = emptyBoard();
        Piece pawn = put(board, PieceColor.WHITE, PieceType.PAWN, 2, 7);
        Piece rook = put(board, PieceColor.BLACK, PieceType.ROOK, 1, 8);

        Command command = board.createCommandForMove(pawn, 2, 7, 1, 8);
        assertInstanceOf(PromotionDecorator.class, command);
        assertInstanceOf(CaptureDecorator.class, ((CommandDecorator) command).getWrapped());

        command.execute();
        assertEquals(PieceType.QUEEN, pawn.getType());
        assertSame(pawn, board.getPieceAt(1, 8));
        assertTrue(command.getDescription().contains("capturing BLACK Rook"));
        assertTrue(command.getDescription().contains("promoting to Queen"));

        command.undo();
        assertEquals(PieceType.PAWN, pawn.getType());
        assertSame(pawn, board.getPieceAt(2, 7));
        assertSame(rook, board.getPieceAt(1, 8));
    }
}
