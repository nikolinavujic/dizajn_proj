package raf.graffito.dsw.model.decorator;

public class ColorR extends ColorDecorator {
    private int amount;

    public ColorR(GraffColor base, int amount) {
        super(base);
        this.amount = amount;
    }

    @Override
    public int getR() {
        return Math.max(0, Math.min(255, base.getR() + amount));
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
    public String getColorRGB() {
        return getR() + "," + getG() + "," + getB();
    }

    @Override
    public void setColorRGB(String colorRGB) {
        String[] parts = colorRGB.split(",");
        int r = Integer.parseInt(parts[0].trim());
        amount = r - base.getR();
    }
}
