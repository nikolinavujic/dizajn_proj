package raf.graffito.dsw.model.decorator;

public class ColorB extends ColorDecorator{

    private int blue;

    public ColorB(GraffColor decoratedColor, int blue) {
        super(decoratedColor);
        this.blue=blue;
    }

    public int getBlue() {
        return blue;
    }
}
