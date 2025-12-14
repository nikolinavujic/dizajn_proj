package raf.graffito.dsw.gui.swing.command;

import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;

public class MoveCommand implements Command {

    private final Slide slide;
    private final ElementItem element;

    private final int xBefore, yBefore;
    private final int xAfter, yAfter;

    public MoveCommand(Slide slide, ElementItem element,
                       int xBefore, int yBefore,
                       int xAfter, int yAfter) {

        this.slide = slide;
        this.element = element;
        this.xBefore = xBefore;
        this.yBefore = yBefore;
        this.xAfter = xAfter;
        this.yAfter = yAfter;
    }

    @Override
    public void execute() {
        element.setX(xAfter);
        element.setY(yAfter);
        slide.notifySubscribers();
    }

    @Override
    public void undo() {
        element.setX(xBefore);
        element.setY(yBefore);
        slide.notifySubscribers();
    }
}
