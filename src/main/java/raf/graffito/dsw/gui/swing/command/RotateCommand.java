package raf.graffito.dsw.gui.swing.command;

import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;

public class RotateCommand implements Command {

    private final Slide slide;
    private final ElementItem element;

    private final double before;
    private final double after;

    public RotateCommand(Slide slide, ElementItem el,
                         double before, double after) {

        this.slide = slide;
        this.element = el;
        this.before = before;
        this.after = after;
    }

    @Override
    public void execute() {
        element.setRotation(after);
        slide.notifySubscribers();
    }

    @Override
    public void undo() {
        element.setRotation(before);
        slide.notifySubscribers();
    }
}
