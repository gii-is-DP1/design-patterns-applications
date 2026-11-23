package es.us.dp1.teachers.chess.match;

import java.util.ArrayList;

final class BoardFixture {

    private static int nextId = 1;

    private BoardFixture() { }

    static ChessBoard emptyBoard() {
        ChessBoard board = new ChessBoard();
        board.setPieces(new ArrayList<>());
        return board;
    }

    static Piece put(ChessBoard board, PieceColor color, PieceType type, int x, int y) {
        Piece piece = new Piece();
        piece.setId(nextId++); // BaseEntity compares entities by id
        piece.setColor(color);
        piece.setType(type);
        piece.setXPosition(x);
        piece.setYPosition(y);
        board.addPiece(piece);
        return piece;
    }
}
