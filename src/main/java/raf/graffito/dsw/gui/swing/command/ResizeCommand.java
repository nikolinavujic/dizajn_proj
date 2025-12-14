package raf.graffito.dsw.gui.swing.command;

import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;

public class ResizeCommand implements Command {

    private final Slide slide;
    private final ElementItem element;

    private final int xB, yB, wB, hB;
    private final int xA, yA, wA, hA;

    public ResizeCommand(Slide slide, ElementItem el,
                         int xB, int yB, int wB, int hB,
                         int xA, int yA, int wA, int hA) {

        this.slide = slide;
        this.element = el;

        this.xB = xB;
        this.yB = yB;
        this.wB = wB;
        this.hB = hB;

        this.xA = xA;
        this.yA = yA;
        this.wA = wA;
        this.hA = hA;
    }

    @Override
    public void execute() {
        element.setX(xA);
        element.setY(yA);
        element.setWidth(wA);
        element.setHeight(hA);
        slide.notifySubscribers();
    }

    @Override
    public void undo() {
        element.setX(xB);
        element.setY(yB);
        element.setWidth(wB);
        element.setHeight(hB);
        slide.notifySubscribers();
    }
}
