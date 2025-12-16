package raf.graffito.dsw.strategy;

import raf.graffito.dsw.prototype.ElementItem;

import java.awt.*;

public interface Strategy {
    void execute(ElementItem item, Context ctx, Point startMouse, Point currentMouse);
}
