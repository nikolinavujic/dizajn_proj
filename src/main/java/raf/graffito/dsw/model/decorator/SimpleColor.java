package raf.graffito.dsw.model.decorator;

public class SimpleColor implements GraffColor {
    private int r;
    private int g;
    private int b;

    public SimpleColor() {
        this(0, 0, 0);
    }

    public SimpleColor(int r, int g, int b) {
        this.r = r;
        this.g = g;
        this.b = b;
    }

    @Override
    public int getR() {
        return r;
    }

    @Override
    public int getG() {
        return g;
    }

    @Override
    public int getB() {
        return b;
    }

    @Override
    public void setR(int r) {
        this.r = r;
    }

    @Override
    public void setG(int g) {
        this.g = g;
    }

    @Override
    public void setB(int b) {
        this.b = b;
    }

    @Override
    public String getColorRGB() {
        return r + "," + g + "," + b;
    }

    @Override
    public void setColorRGB(String colorRGB) {
        String[] parts = colorRGB.split(",");
        if (parts.length == 3) {
            this.r = Integer.parseInt(parts[0].trim());
            this.g = Integer.parseInt(parts[1].trim());
            this.b = Integer.parseInt(parts[2].trim());
        }
    }
}
