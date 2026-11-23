package es.us.dp1.teachers.chess.match;

import org.jpatterns.gof.CommandPattern;
import org.jpatterns.gof.CompositePattern;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@CommandPattern.ConcreteCommand
@CompositePattern.Leaf
@Entity
@Getter
@Setter
public class MovePieceCommand extends Command {

    @ManyToOne
    @JsonSerialize
    private Piece piece;
    @JsonSerialize
    private int fromX;
    @JsonSerialize
    private int fromY;
    @JsonSerialize
    private int toX;
    @JsonSerialize
    private int toY;
    // Stored because the type of the piece can change later (promotion)
    @JsonSerialize
    private String pieceName;

    public MovePieceCommand() {
        super();
    }

    public MovePieceCommand(Piece piece, int fromX, int fromY, int toX, int toY) {
        this.piece = piece;
        this.fromX = fromX;
        this.fromY = fromY;
        this.toX = toX;
        this.toY = toY;
        this.pieceName = piece.color + " " + piece.type.getName();
    }

    @Override
    public void execute() {
        piece.setXPosition(toX);
        piece.setYPosition(toY);
    }

    @Override
    public void undo() {
        piece.setXPosition(fromX);
        piece.setYPosition(fromY);
    }

    @Override
    public String toString() {
        return pieceName + " from (" + fromX + ", " + fromY + ") to (" + toX + ", " + toY + ")";
    }

}
