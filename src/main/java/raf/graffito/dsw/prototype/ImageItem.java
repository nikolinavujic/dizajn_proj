package raf.graffito.dsw.prototype;

public class ImageItem extends ElementItem implements Prototype {

    private int x, y, width, height;

    public ImageItem(int x, int y, int width, int height) {
        super(x, y, width, height, "Image");
    }

    @Override
    public Prototype clone() {
        ImageItem copy = new ImageItem(x+2, y+2, width, height);
        return copy;
    }

    public void setX(int x) {
        this.x = x;
        super.setX(x);
    }

    public void setY(int y) {
        this.y = y;
        super.setY(y);
    }

    public void setWidth(int width) {
        this.width = width;
        super.setWidth(width);
    }

    public void setHeight(int height) {
        this.height = height;
        super.setHeight(height);
    }
}

