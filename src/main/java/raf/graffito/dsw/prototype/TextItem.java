package raf.graffito.dsw.prototype;

public class TextItem extends ElementItem implements Prototype {
    public TextItem(int x, int y, int width, int height, String type) {
        super(x, y, width, height, type);
    }

    @Override
    public Prototype clone() {
        return null;
    }
}
