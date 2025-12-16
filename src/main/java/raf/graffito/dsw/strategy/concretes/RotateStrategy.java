package raf.graffito.dsw.strategy.concretes;

import raf.graffito.dsw.strategy.Context;
import raf.graffito.dsw.strategy.Strategy;
import raf.graffito.dsw.prototype.ElementItem;

import java.awt.*;

public class RotateStrategy implements Strategy {
    @Override
    public void execute(ElementItem item, Context ctx, Point startMouse, Point currentMouse) {
        Rectangle r = ctx.getStartBounds();
        Point center = new Point(r.x + r.width / 2, r.y + r.height / 2);

        double a1 = Math.atan2(startMouse.y - center.y, startMouse.x - center.x);
        double a2 = Math.atan2(currentMouse.y - center.y, currentMouse.x - center.x);
        double delta = Math.toDegrees(a2 - a1);

        item.setRotation(delta); // ili dodaj na postojeću rotaciju
    }
}
