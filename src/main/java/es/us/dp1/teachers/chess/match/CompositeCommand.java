package es.us.dp1.teachers.chess.match;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.jpatterns.gof.CompositePattern;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinTable;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;

@CompositePattern.Composite
@Entity
public class CompositeCommand extends Command {

    private String label;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinTable(name = "composite_command_children")
    @OrderColumn(name = "position")
    @JsonIgnore
    private List<Command> children = new ArrayList<>();

    protected CompositeCommand() {
        super();
    }

    public CompositeCommand(String label, Command... commands) {
        this.label = label;
        this.children.addAll(List.of(commands));
    }

    @Override
    public void execute() {
        children.forEach(Command::execute);
    }

    @Override
    public void undo() {
        // Children are undone in reverse order
        for (int i = children.size() - 1; i >= 0; i--)
            children.get(i).undo();
    }

    @Override
    public String toString() {
        return label + ": " + children.stream().map(Command::toString).collect(Collectors.joining(" + "));
    }
}
