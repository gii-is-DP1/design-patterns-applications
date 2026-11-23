package es.us.dp1.teachers.chess.match;

import org.jpatterns.gof.DecoratorPattern;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@DecoratorPattern.ConcreteDecorator
@Entity
public class CaptureDecorator extends CommandDecorator {

    @ManyToOne
    @JsonIgnore
    private Piece capturedPiece;

    @ManyToOne
    @JsonIgnore
    private ChessBoard captureBoard;

    private String capturedName;

    protected CaptureDecorator() {
        super();
    }

    public CaptureDecorator(Command wrapped, Piece capturedPiece) {
        super(wrapped);
        this.capturedPiece = capturedPiece;
        this.captureBoard = capturedPiece.getBoard();
        this.capturedName = capturedPiece.getColor() + " " + capturedPiece.getType().getName();
    }

    @Override
    public void execute() {
        // The captured piece leaves the board before the attacker takes its square
        captureBoard.getPieces().remove(capturedPiece);
        capturedPiece.setBoard(null);
        super.execute();
    }

    @Override
    public void undo() {
        // Exactly the reverse order of execute
        super.undo();
        captureBoard.addPiece(capturedPiece);
    }

    @Override
    public String toString() {
        return super.toString() + " capturing " + capturedName;
    }
}
