package raf.graffito.dsw.model.decorator;

import lombok.Getter;

@Getter
public abstract class ColorDecorator implements GraffColor {
    private GraffColor decoratedColor;

    public ColorDecorator(GraffColor decoratedColor) {
        this.decoratedColor = decoratedColor;
    }

    @Override
    public String getColorRGB() {
        return decoratedColor.getColorRGB();
    }

    @Override
    public void setColorRGB(String colorRGB) {
        decoratedColor.setColorRGB(colorRGB);
    }

    @Override
    public int getR() {
        return decoratedColor.getR();
    }

    @Override
    public int getG() {
        return decoratedColor.getG();
    }

    @Override
    public int getB() {
        return decoratedColor.getB();
    }

    @Override
    public void setR(int r) {
        decoratedColor.setR(r);
    }

    @Override
    public void setG(int g) {
        decoratedColor.setG(g);
    }

    @Override
    public void setB(int b) {
        decoratedColor.setB(b);
    }
}
