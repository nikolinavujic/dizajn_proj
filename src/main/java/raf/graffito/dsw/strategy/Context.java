package raf.graffito.dsw.strategy;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.prototype.ElementItem;

import java.awt.*;

@Getter
@Setter

public class Context {
    private Strategy currStrategy;

    private int activeHandle;
    private Rectangle startBounds;

    public Context(Strategy strategy) {
        this.currStrategy = strategy;
    }

    public void executeStrategy(ElementItem item, Point start, Point current){
        if (currStrategy != null) {
            currStrategy.execute(item, this, start, current);
        }
    }
}
