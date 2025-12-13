package raf.graffito.dsw.prototype;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Slide;

import java.awt.*;
import java.awt.geom.AffineTransform;

@Getter
@Setter
public class TextItem extends ElementItem {
    private String text = "Text";

    public TextItem(String type, Slide slide, int x, int y, int width, int height, double rotation) {
        super(type, slide, x, y, width, height, rotation);
    }

    @Override
    public void draw(Graphics2D g2, double zoom) {
        AffineTransform old = g2.getTransform();
        g2.scale(zoom, zoom);

        if (getRotation() != 0) {
            g2.rotate(Math.toRadians(getRotation()), getX() + getWidth() / 2.0, getY() + getHeight() / 2.0);
        }

        g2.setColor(Color.WHITE);
        g2.fillRect(getX(), getY(), getWidth(), getHeight());
        g2.setColor(Color.BLACK);
        g2.drawRect(getX(), getY(), getWidth(), getHeight());

        g2.setColor(Color.BLACK);
        g2.setFont(g2.getFont().deriveFont(14f));
        FontMetrics fm = g2.getFontMetrics();
        String toDraw = (text != null ? text : "");
        int tx = getX() + 4;
        int ty = getY() + fm.getAscent() + 4;
        g2.drawString(toDraw, tx, ty);

        if (isSelected()) {
            g2.setColor(Color.ORANGE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRect(getX() - 2, getY() - 2, getWidth() + 4, getHeight() + 4);
        }

        g2.setTransform(old);
    }

    @Override
    public Prototype clone() {
        TextItem t = new TextItem(this.getType(), this.getSlide(), this.getX() + 4, this.getY() + 4, this.getWidth(), this.getHeight(), this.getRotation());
        t.setText(this.getText());
        return t;
    }
}
