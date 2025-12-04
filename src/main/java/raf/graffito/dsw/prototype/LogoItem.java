package raf.graffito.dsw.prototype;

public class LogoItem extends ElementItem implements Prototype {
    public LogoItem(int x, int y, int width, int height, String type) {
        super(x, y, width, height, type);
    }

    @Override
    public Prototype clone() {
        return null;
    }
}
