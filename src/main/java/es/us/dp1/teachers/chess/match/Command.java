package es.us.dp1.teachers.chess.match;

import org.jpatterns.gof.CommandPattern;
import org.jpatterns.gof.CompositePattern;

import es.us.dp1.teachers.chess.model.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;

@CommandPattern.Command
@CompositePattern.Component
@Entity
@Inheritance
public abstract class Command extends BaseEntity{
    public abstract void execute();
    public abstract void undo();

    // Shown in the movements history of the frontend
    public String getDescription() {
        return toString();
    }
}
