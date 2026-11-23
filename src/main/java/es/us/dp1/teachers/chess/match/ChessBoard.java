package es.us.dp1.teachers.chess.match;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import es.us.dp1.teachers.chess.exceptions.IllegalMoveException;
import es.us.dp1.teachers.chess.model.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ChessBoard extends BaseEntity implements Cloneable{
    boolean creatorTurn; // Not necessary anymore because we have the state pattern
    LocalDateTime currentTurnStart;
    boolean jaque;

    @OneToMany(mappedBy = "board", cascade = CascadeType.ALL)
    List<Piece> pieces;

    public void addPiece(Piece piece) {
        piece.setBoard(this);
        if(!pieces.contains(piece))
            pieces.add(piece);
    }

    public Piece getPieceAt(int x, int y) {
        for(Piece piece : pieces) {
            if(piece.getXPosition()==x && piece.getYPosition()==y)
                return piece;
        }
        return null;
    }

    // Single point where the command for a move is created
    public Command createCommandForMove(Piece piece, int fromX, int fromY, int toX, int toY) {
        Piece destination = getPieceAt(toX, toY);
        if (destination != null && destination.getColor() == piece.getColor())
            throw new IllegalMoveException("You already have a piece on that square");

        Command command = new MovePieceCommand(piece, fromX, fromY, toX, toY);
        if (destination != null)
            command = new CaptureDecorator(command, destination);
        if (isPromotion(piece, toY))
            command = new PromotionDecorator(command, piece, PieceType.QUEEN);
        return command;
    }

    private boolean isPromotion(Piece piece, int toY) {
        return piece.getType() == PieceType.PAWN
            && toY == (piece.getColor() == PieceColor.WHITE ? 8 : 1);
    }

    public ChessBoard clone() {
        ChessBoard board = new ChessBoard();
        board.setCreatorTurn(this.isCreatorTurn());
        board.setCurrentTurnStart(this.getCurrentTurnStart());
        board.setJaque(this.isJaque());
        board.pieces = new ArrayList<>(pieces.size());
        for(Piece piece : this.getPieces()) {
            Piece newPiece=piece.clone();
            newPiece.setBoard(board);
            board.pieces.add(newPiece);
        }
        return board;
    }


}
