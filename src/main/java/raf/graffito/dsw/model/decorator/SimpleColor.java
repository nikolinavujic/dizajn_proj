package raf.graffito.dsw.model.decorator;

public class SimpleColor implements GraffColor {
    private int r = 255;
    private int g = 255;
    private int b = 255;

    @Override
    public int getR() {
        return this.r;
    }

    @Override
    public int getG() {
        return this.g;
    }

    @Override
    public int getB() {
        return this.b;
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
        try {
            String[] parts = colorRGB.split(",");
            this.r = Integer.parseInt(parts[0].trim());
            this.g = Integer.parseInt(parts[1].trim());
            this.b = Integer.parseInt(parts[2].trim());
        } catch (Exception e) {
            System.out.println("Nevalidnan format RGB: " + colorRGB);
            this.r = 255;
            this.g = 255;
            this.b = 255;
        }
    }
}
