package raf.graffito.dsw.model.decorator;

public class ColorG extends ColorDecorator {
    private int amount;

    public ColorG(GraffColor base, int amount) {
        super(base);
        this.amount = amount;
    }

    @Override
    public int getR() {
        return base.getR();
    }

    @Override
    public int getG() {
        return Math.max(0, Math.min(255, base.getG() + amount));
    }

    @Override
    public int getB() {
        return base.getB();
    }

    @Override
    public String getColorRGB() {
        return getR() + "," + getG() + "," + getB();
    }

    @Override
    public void setColorRGB(String colorRGB) {
        String[] parts = colorRGB.split(",");
        int g = Integer.parseInt(parts[1].trim());
        amount = g - base.getG();
    }
}
