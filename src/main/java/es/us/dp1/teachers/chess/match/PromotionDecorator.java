package es.us.dp1.teachers.chess.match;

import org.jpatterns.gof.DecoratorPattern;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;

@DecoratorPattern.ConcreteDecorator
@Entity
public class PromotionDecorator extends CommandDecorator {

    @ManyToOne
    @JsonIgnore
    private Piece promotedPiece;

    @Enumerated(EnumType.STRING)
    private PieceType originalType;

    @Enumerated(EnumType.STRING)
    private PieceType promotedType;

    protected PromotionDecorator() {
        super();
    }

    public PromotionDecorator(Command wrapped, Piece promotedPiece, PieceType promotedType) {
        super(wrapped);
        this.promotedPiece = promotedPiece;
        this.originalType = promotedPiece.getType();
        this.promotedType = promotedType;
    }

    @Override
    public void execute() {
        super.execute();
        promotedPiece.setType(promotedType);
    }

    @Override
    public void undo() {
        promotedPiece.setType(originalType);
        super.undo();
    }

    @Override
    public String toString() {
        return super.toString() + " promoting to " + promotedType.getName();
    }
}
