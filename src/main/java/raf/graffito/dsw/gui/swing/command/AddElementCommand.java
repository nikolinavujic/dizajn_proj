package raf.graffito.dsw.gui.swing.command;

import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;

public class AddElementCommand implements Command {

    private final Slide slide;
    private final ElementItem element;

    public AddElementCommand(Slide slide, ElementItem element) {
        this.slide = slide;
        this.element = element;
    }

    @Override
    public void execute() {
        slide.addElement(element);
    }

    @Override
    public void undo() {
        slide.removeElement(element);
    }
}
