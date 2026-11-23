package es.us.dp1.teachers.chess.match;

import org.jpatterns.gof.CommandPattern;

import com.fasterxml.jackson.annotation.JsonIgnore;

import es.us.dp1.teachers.chess.model.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@CommandPattern.Receiver
public class Piece extends BaseEntity implements Cloneable{

    @Min(1)
    @Max(8)
    Integer xPosition;

    @Min(1)
    @Max(8)
    Integer yPosition;

    @ManyToOne
    @JsonIgnore
    ChessBoard board;

    @Enumerated(EnumType.STRING)
    PieceType type;

    @Enumerated(EnumType.STRING)
    PieceColor color;

    // Not persisted: it is obtained from the shared pool using type and color
    @JsonIgnore
    public PieceFlyweight getFlyweight() {
        return PieceFlyweightFactory.of(type, color);
    }

    public Piece clone() {
        Piece piece = new Piece();
        piece.setXPosition(this.getXPosition());
        piece.setYPosition(this.getYPosition());
        piece.setType(this.getType());
        piece.setColor(this.getColor());
        return piece;
    }
}
