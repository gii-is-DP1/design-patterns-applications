package es.us.dp1.teachers.chess.match;

import org.jpatterns.gof.DecoratorPattern;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import lombok.Getter;

@DecoratorPattern.Decorator
@Entity
@Getter
public abstract class CommandDecorator extends Command {

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Command wrapped;

    protected CommandDecorator() {
        super();
    }

    protected CommandDecorator(Command wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public void execute() {
        wrapped.execute();
    }

    @Override
    public void undo() {
        wrapped.undo();
    }

    @Override
    public String toString() {
        return wrapped.toString();
    }
}
