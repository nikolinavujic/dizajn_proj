package raf.graffito.dsw.model.decorator;

public class ColorR extends ColorDecorator {

    private int red;

    public ColorR(GraffColor decoratedColor, int red) {
        super(decoratedColor);
        this.red = red;
    }
}
