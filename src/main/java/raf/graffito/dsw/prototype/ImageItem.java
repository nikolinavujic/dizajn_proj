package raf.graffito.dsw.prototype;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.model.proxy.ImageProxy;
import raf.graffito.dsw.model.structures.Slide;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;

@Getter
@Setter
public class ImageItem extends ElementItem implements Prototype {
    private transient Image image;
    private String imagePath;
    private transient ImageProxy imageProxy;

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

        if (image == null && imagePath != null && !imagePath.isEmpty()) {
            if (imageProxy == null) {
                imageProxy = new ImageProxy(imagePath);
            }
            image = imageProxy.getImage();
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

        g2.setTransform(before);
    }

    @Override
    public boolean containsPoint(int px, int py, double zoom) {
        return super.containsPoint(px, py, zoom);
    }

    @Override
    public Prototype clone() {
        ImageItem clone = new ImageItem(this.getType(), this.getSlide(),
                this.getX() + 15, this.getY() + 15,
                this.getWidth(), this.getHeight(),
                this.getRotation());

        clone.setImagePath(this.getImagePath());

        if (this.getImagePath() != null && !this.getImagePath().isEmpty()) {
        } else if (this.image != null) {
            BufferedImage bufferedImage = new BufferedImage(
                    this.image.getWidth(null),
                    this.image.getHeight(null),
                    BufferedImage.TYPE_INT_ARGB
            );
            Graphics2D g2 = bufferedImage.createGraphics();
            g2.drawImage(this.image, 0, 0, null);
            g2.dispose();
            clone.setImage(bufferedImage);
        }
        return clone;
    }

    public void setImagePath(String path) {
        if (path != null) {
            File projectDir = new File(System.getProperty("user.dir"));
            File imageFile = new File(path);

            try {
                this.imagePath = projectDir.toPath().relativize(imageFile.toPath()).toString();
            } catch (Exception e) {
                this.imagePath = path;
            }

            this.imageProxy = null;
            this.image = null;
        } else {
            this.imagePath = null;
            this.imageProxy = null;
            this.image = null;
        }
    }

    @JsonIgnore
    public void loadImage() {
        if (imagePath == null || imagePath.isEmpty()) {
            System.err.println("ImageItem: imagePath je null ili prazan");
            return;
        }

        if (imageProxy == null) {
            imageProxy = new ImageProxy(imagePath);
        }

        this.image = imageProxy.getImage();

        if (this.image == null) {
            try {
                File imageFile;

                if (new File(imagePath).isAbsolute()) {
                    imageFile = new File(imagePath);
                } else {
                    imageFile = new File(System.getProperty("user.dir"), imagePath);
                }

                if (!imageFile.exists()) {
                    System.err.println("ImageItem: Fajl ne postoji: " + imageFile.getAbsolutePath());
                    return;
                }

                image = new ImageIcon(imageFile.getAbsolutePath()).getImage();

                if (image == null) {
                    System.err.println("ImageItem: Nije moguće učitati sliku: " + imageFile.getAbsolutePath());
                }
            } catch (Exception e) {
                System.err.println("ImageItem: Greška pri učitavanju slike: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @JsonIgnore
    public ImageProxy getImageProxy() {
        if (imageProxy == null && imagePath != null && !imagePath.isEmpty()) {
            imageProxy = new ImageProxy(imagePath);
        }
        return imageProxy;
    }
}
