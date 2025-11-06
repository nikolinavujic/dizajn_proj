package raf.graffito.dsw.model.decorator;

public class ColorG extends ColorDecorator{

    private int green;

    public ColorG(GraffColor decoratedColor, int green) {
        super(decoratedColor);
        this.green=green;
    }
}
