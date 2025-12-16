package raf.graffito.dsw.strategy.concretes;

import raf.graffito.dsw.strategy.Context;
import raf.graffito.dsw.strategy.Strategy;
import raf.graffito.dsw.prototype.ElementItem;

import java.awt.*;

public class ResizeStrategy implements Strategy {

    public static final int MIN_SIZE = 20;

    @Override
    public void execute(ElementItem item, Context ctx, Point startMouse, Point currentMouse) {

        Rectangle r = ctx.getStartBounds();
        int dx = currentMouse.x - startMouse.x;
        int dy = currentMouse.y - startMouse.y;

        int x = r.x;
        int y = r.y;
        int w = r.width;
        int h = r.height;

        int handle = ctx.getActiveHandle();

        switch (handle) {
            case 0: // TOP-LEFT
                x += dx;  y += dy;
                w -= dx;  h -= dy;
                break;
            case 1: // TOP
                y += dy;  h -= dy;
                break;
            case 2: // TOP-RIGHT
                w += dx;
                y += dy;  h -= dy;
                break;
            case 3: // RIGHT
                w += dx;
                break;
            case 4: // BOTTOM-RIGHT
                w += dx;  h += dy;
                break;
            case 5: // BOTTOM
                h += dy;
                break;
            case 6: // BOTTOM-LEFT
                x += dx;
                w -= dx;  h += dy;
                break;
            case 7: // LEFT
                x += dx;
                w -= dx;
                break;
        }

        // 🔒 ANCHORED MIN SIZE
        if (w < MIN_SIZE) {
            if (handle == 0 || handle == 6 || handle == 7) {
                x -= (MIN_SIZE - w);
            }
            w = MIN_SIZE;
        }

        if (h < MIN_SIZE) {
            if (handle == 0 || handle == 1 || handle == 2) {
                y -= (MIN_SIZE - h);
            }
            h = MIN_SIZE;
        }

        item.setX(x);
        item.setY(y);
        item.setWidth(w);
        item.setHeight(h);
    }
}
