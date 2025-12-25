package raf.graffito.dsw.prototype;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.model.composite.GraffLeaf;
import raf.graffito.dsw.model.structures.Slide;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;

@Setter
@Getter
public abstract class ElementItem extends GraffLeaf implements Prototype {

    private String type;
    private int x, y, width, height, initialWidth, initialHeight;
    private double rotation;
    private boolean selected = false;
    private Slide slide;

    public ElementItem(String type, Slide slide, int x, int y, int width, int height, double rotation) {
        super(slide, type);
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.rotation = rotation;
        this.slide = slide;
        this.type = type;
        this.setParent(null);
        this.initialWidth = width;
        this.initialHeight = height;
    }

    public abstract void draw(Graphics2D g2, double zoom);

    public boolean containsPoint(int px, int py, double zoom) {
        double zx = px / zoom;
        double zy = py / zoom;

        double cx = x + width / 2.0;
        double cy = y + height / 2.0;

        AffineTransform inv = new AffineTransform();
        inv.rotate(Math.toRadians(-rotation), cx, cy);

        Point2D.Double src = new Point2D.Double(zx, zy);
        Point2D.Double dst = new Point2D.Double();
        inv.transform(src, dst);

        return dst.x >= x && dst.x <= x + width &&
                dst.y >= y && dst.y <= y + height;
    }

    public void moveBy(int dx, int dy) {
        x += dx;
        y += dy;
    }
    public Rectangle getRotatedBounds() {
        double theta = Math.toRadians(rotation);

        int newW = (int) (Math.abs(width * Math.cos(theta)) + Math.abs(height * Math.sin(theta)));
        int newH = (int) (Math.abs(height * Math.cos(theta)) + Math.abs(width * Math.sin(theta)));

        return new Rectangle(x, y, newW, newH);
    }

    @Override
    public abstract Prototype clone();

    public Rectangle[] getHandleRects() {
        int x = getX();
        int y = getY();
        int w = getWidth();
        int h = getHeight();
        int size = 10; // veličina handle-a

        return new Rectangle[]{
                new Rectangle(x - size, y - size, size, size),             // TL
                new Rectangle(x + w / 2 - size / 2, y - size, size, size),    // T
                new Rectangle(x + w, y - size, size, size),               // TR
                new Rectangle(x + w, y + h / 2 - size / 2, size, size),       // R
                new Rectangle(x + w, y + h, size, size),                  // BR
                new Rectangle(x + w / 2 - size / 2, y + h, size, size),       // B
                new Rectangle(x - size, y + h, size, size),               // BL
                new Rectangle(x - size, y + h / 2 - size / 2, size, size)     // L
        };
    }
}
