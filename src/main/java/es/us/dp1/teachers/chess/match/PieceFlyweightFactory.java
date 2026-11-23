package es.us.dp1.teachers.chess.match;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.jpatterns.gof.FlyweightPattern;

@FlyweightPattern.FlyweightFactory
public final class PieceFlyweightFactory {

    private static final Map<String, PieceFlyweight> POOL = new ConcurrentHashMap<>();

    private PieceFlyweightFactory() { }

    public static PieceFlyweight of(PieceType type, PieceColor color) {
        return POOL.computeIfAbsent(type.name() + "-" + color.name(), key -> new PieceFlyweight(type, color));
    }

    public static int poolSize() {
        return POOL.size();
    }
}
