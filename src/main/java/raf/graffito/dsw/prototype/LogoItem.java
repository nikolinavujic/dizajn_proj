package raf.graffito.dsw.prototype;

import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Slide;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

public class LogoItem extends ElementItem implements Prototype {
    public LogoItem(String type, Slide slide, int x, int y, int width, int height, double rotation) {
        super(type, slide, x, y, width, height, rotation);
    }

    @Override
    public void draw(Graphics2D g2, double zoom) {
        AffineTransform before = g2.getTransform();

        double centerX = getX() + getWidth() / 2.0;
        double centerY = getY() + getHeight() / 2.0;
        if (getRotation() != 0) {
            g2.rotate(Math.toRadians(getRotation()), centerX, centerY);
        }

        // simple abstract logo: triangle + circle
        int cx = getX() + getWidth() / 2;
        int cy = getY() + getHeight() / 2;
        Path2D triangle = new Path2D.Double();
        triangle.moveTo(cx, getY());
        triangle.lineTo(getX() + getWidth(), getY() + getHeight());
        triangle.lineTo(getX(), getY() + getHeight());
        triangle.closePath();

        g2.setColor(new Color(100, 150, 200));
        g2.fill(triangle);
        g2.setColor(Color.WHITE);
        g2.fillOval(cx - getWidth() / 8, cy - getHeight() / 8, getWidth() / 4, getHeight() / 4);

        if (isSelected()) {
            g2.setColor(Color.ORANGE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRect(getX() - 2, getY() - 2, getWidth() + 4, getHeight() + 4);
        }

        g2.setTransform(before);
    }

    @Override
    public Prototype clone() {
        return new LogoItem(this.getType(), this.getSlide(), this.getX() + 4, this.getY() + 4, this.getWidth(), this.getHeight(), this.getRotation());
    }
}