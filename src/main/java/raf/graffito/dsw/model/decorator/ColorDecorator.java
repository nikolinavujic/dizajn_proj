package raf.graffito.dsw.model.decorator;

import lombok.Getter;

@Getter
public abstract class ColorDecorator implements GraffColor {
    protected GraffColor base;

    public ColorDecorator(GraffColor base) {
        this.base = base;
    }

    @Override
    public int getR() {
        return base.getR();
    }

    @Override
    public int getG() {
        return base.getG();
    }

    @Override
    public int getB() {
        return base.getB();
    }

    @Override
    public void setR(int r) {
        base.setR(r);
    }

    @Override
    public void setG(int g) {
        base.setG(g);
    }

    @Override
    public void setB(int b) {
        base.setB(b);
    }

    @Override
    public String getColorRGB() {
        return base.getColorRGB();
    }
}

