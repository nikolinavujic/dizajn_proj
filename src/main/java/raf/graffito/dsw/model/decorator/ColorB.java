package raf.graffito.dsw.model.decorator;

public class ColorB extends ColorDecorator {
    private int amount;

    public ColorB(GraffColor base, int amount) {
        super(base);
        this.amount = amount;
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
        return Math.max(0, Math.min(255, base.getB() + amount));
    }

    @Override
    public String getColorRGB() {
        return getR() + "," + getG() + "," + getB();
    }

    @Override
    public void setColorRGB(String colorRGB) {
        String[] parts = colorRGB.split(",");
        int b = Integer.parseInt(parts[2].trim());
        amount = b - base.getB();
    }
}
