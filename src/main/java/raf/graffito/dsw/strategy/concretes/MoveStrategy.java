package raf.graffito.dsw.strategy.concretes;

import raf.graffito.dsw.strategy.Context;
import raf.graffito.dsw.strategy.Strategy;
import raf.graffito.dsw.prototype.ElementItem;

import java.awt.*;

public class MoveStrategy implements Strategy {
    @Override
    public void execute(ElementItem item, Context ctx, Point startMouse, Point currentMouse) {
        Rectangle r = ctx.getStartBounds();
        int dx = currentMouse.x - startMouse.x;
        int dy = currentMouse.y - startMouse.y;

        item.setX(r.x + dx);
        item.setY(r.y + dy);
    }
}
