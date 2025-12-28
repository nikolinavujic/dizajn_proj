package raf.graffito.dsw.strategy.concretes;

import raf.graffito.dsw.strategy.Context;
import raf.graffito.dsw.strategy.HandlePosition;
import raf.graffito.dsw.strategy.Strategy;
import raf.graffito.dsw.prototype.ElementItem;

import java.awt.*;

public class ResizeStrategy implements Strategy {
    public static final int MIN_SIZE = 20;

    @Override
    public void execute(ElementItem item, Context ctx, Point startMouse, Point currentMouse) {
        Rectangle start = ctx.getStartBounds();
        HandlePosition handle = ctx.getHandle();
        double rotation = Math.toRadians(item.getRotation());

        double dx = currentMouse.x - startMouse.x;
        double dy = currentMouse.y - startMouse.y;

        double localDx = dx * Math.cos(rotation) + dy * Math.sin(rotation);
        double localDy = -dx * Math.sin(rotation) + dy * Math.cos(rotation);

        int x = start.x;
        int y = start.y;
        int w = start.width;
        int h = start.height;

        switch (handle) {
            case EAST:
                w += localDx;
                if (w < MIN_SIZE) w = MIN_SIZE;
                break;

            case WEST:
                x += localDx;
                w -= localDx;
                if (w < MIN_SIZE) {
                    x -= (MIN_SIZE - w);
                    w = MIN_SIZE;
                }
                break;

            case SOUTH:
                h += localDy;
                if (h < MIN_SIZE) h = MIN_SIZE;
                break;

            case NORTH:
                y += localDy;
                h -= localDy;
                if (h < MIN_SIZE) {
                    y -= (MIN_SIZE - h);
                    h = MIN_SIZE;
                }
                break;

            case SOUTH_EAST:
                w += localDx;
                h += localDy;
                if (w < MIN_SIZE) w = MIN_SIZE;
                if (h < MIN_SIZE) h = MIN_SIZE;
                break;

            case SOUTH_WEST:
                x += localDx;
                w -= localDx;
                y += localDy;
                h -= localDy;
                if (w < MIN_SIZE) {
                    x -= (MIN_SIZE - w);
                    w = MIN_SIZE;
                }
                if (h < MIN_SIZE) {
                    y -= (MIN_SIZE - h);
                    h = MIN_SIZE;
                }
                break;

            case NORTH_EAST:
                w += localDx;
                y += localDy;
                h -= localDy;
                if (w < MIN_SIZE) w = MIN_SIZE;
                if (h < MIN_SIZE) {
                    y -= (MIN_SIZE - h);
                    h = MIN_SIZE;
                }
                break;

            case NORTH_WEST:
                x += localDx;
                w -= localDx;
                y += localDy;
                h -= localDy;
                if (w < MIN_SIZE) {
                    x -= (MIN_SIZE - w);
                    w = MIN_SIZE;
                }
                if (h < MIN_SIZE) {
                    y -= (MIN_SIZE - h);
                    h = MIN_SIZE;
                }
                break;
        }

        item.setX(x);
        item.setY(y);
        item.setWidth(w);
        item.setHeight(h);
    }
}