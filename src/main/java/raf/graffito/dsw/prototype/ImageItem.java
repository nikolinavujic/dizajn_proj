package raf.graffito.dsw.prototype;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Slide;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;

@Getter
@Setter

public class ImageItem extends ElementItem implements Prototype {
    private transient Image image;
    private String imagePath;

    public ImageItem(String type, Slide slide, int x, int y, int width, int height, double rotation) {
        super(type, slide, x, y, width, height, rotation);
    }

    @Override
    public void draw(Graphics2D g2, double zoom) {
        // Save transform
        AffineTransform before = g2.getTransform();

        double centerX = getX() + getWidth() / 2.0;
        double centerY = getY() + getHeight() / 2.0;

        if (getRotation() != 0) {
            g2.rotate(Math.toRadians(getRotation()), centerX, centerY);
        }

        if (image != null) {
            g2.drawImage(image, getX(), getY(), getWidth(), getHeight(), null);
        } else {
            g2.setColor(Color.LIGHT_GRAY);
            g2.fillRect(getX(), getY(), getWidth(), getHeight());
            g2.setColor(Color.DARK_GRAY);
            g2.drawRect(getX(), getY(), getWidth(), getHeight());
        }

        if (isSelected()) {
            g2.setColor(Color.ORANGE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRect(getX() - 2, getY() - 2, getWidth() + 4, getHeight() + 4);
        }

        // Restore transform
        g2.setTransform(before);
    }

    @Override
    public boolean containsPoint(int px, int py, double zoom) {
        return super.containsPoint(px, py, zoom);
    }

    @Override
    public Prototype clone() {
        return new ImageItem(this.getType(), this.getSlide(), this.getX() + 4, this.getY() + 4, this.getWidth(), this.getHeight(), this.getRotation());
    }
    @JsonIgnore
    public void loadImage() {
        if (imagePath == null) return;
        image = new ImageIcon(imagePath).getImage();
    }
}