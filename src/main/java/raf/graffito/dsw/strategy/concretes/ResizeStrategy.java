package raf.graffito.dsw.strategy.concretes;

import raf.graffito.dsw.strategy.Context;
import raf.graffito.dsw.strategy.HandlePosition;
import raf.graffito.dsw.strategy.Strategy;
import raf.graffito.dsw.prototype.ElementItem;

import java.awt.*;

public class ResizeStrategy implements Strategy {

    public static final int MIN_SIZE = 20;

    @Override
    public void execute(ElementItem item,
                        Context ctx,
                        Point startMouse,
                        Point currentMouse) {

        Rectangle start = ctx.getStartBounds();
        HandlePosition handle = ctx.getHandle();

        double dx = currentMouse.x - startMouse.x;
        double dy = currentMouse.y - startMouse.y;

        double angle = Math.toRadians(item.getRotation());

        double localDx =  dx * Math.cos(angle) + dy * Math.sin(angle);
        double localDy = -dx * Math.sin(angle) + dy * Math.cos(angle);

        int x = start.x;
        int y = start.y;
        int w = start.width;
        int h = start.height;

        switch (handle) {

            case EAST -> w += localDx;
            case SOUTH -> h += localDy;

            case SOUTH_EAST -> {
                w += localDx;
                h += localDy;
            }

            case WEST -> {
                x += localDx;
                w -= localDx;
            }

            case NORTH -> {
                y += localDy;
                h -= localDy;
            }

            case NORTH_WEST -> {
                x += localDx;
                y += localDy;
                w -= localDx;
                h -= localDy;
            }

            case NORTH_EAST -> {
                y += localDy;
                w += localDx;
                h -= localDy;
            }

            case SOUTH_WEST -> {
                x += localDx;
                w -= localDx;
                h += localDy;
            }

            default -> {
                return; // NONE ili ROTATE
            }
        }

        if (w < MIN_SIZE) w = MIN_SIZE;
        if (h < MIN_SIZE) h = MIN_SIZE;

        item.setX(x);
        item.setY(y);
        item.setWidth(w);
        item.setHeight(h);
    }
}

