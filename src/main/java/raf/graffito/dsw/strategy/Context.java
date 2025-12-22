package raf.graffito.dsw.strategy;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.prototype.ElementItem;

import java.awt.*;

@Getter
@Setter

public class Context {

    private Strategy currStrategy;

    private Rectangle startBounds;
    private HandlePosition handle;

    private double startRotation;

    public Context(Strategy strategy) {
        this.currStrategy = strategy;
        this.handle = HandlePosition.NONE;
    }

    public void executeStrategy(ElementItem item, Point start, Point current) {
        if (currStrategy != null) {
            currStrategy.execute(item, this, start, current);
        }
    }
}
