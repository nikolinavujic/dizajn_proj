package raf.graffito.dsw.model.decorator;

public abstract class ColorDecorator implements GraffColor {
    private GraffColor decoratedColor;

    public ColorDecorator(GraffColor decoratedColor) {
        this.decoratedColor = decoratedColor;
    }

    @Override
    public String getColor() {
        return null;
    }
}
