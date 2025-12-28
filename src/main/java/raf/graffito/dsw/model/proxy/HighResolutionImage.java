package raf.graffito.dsw.model.proxy;

import javax.swing.ImageIcon;
import java.awt.Image;
import java.io.File;

public class HighResolutionImage implements ImageSource {
    private String imagePath;
    private Image image;

    public HighResolutionImage(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public Image getImage() {
        if (image == null) {
            loadImageFromDisk();
        }
        return image;
    }

    private void loadImageFromDisk() {
        try {
            File imageFile;
            if (new File(imagePath).isAbsolute()) {
                imageFile = new File(imagePath);
            } else {
                imageFile = new File(System.getProperty("user.dir"), imagePath);
            }

            if (!imageFile.exists()) {
                System.err.println("HighResolutionImage: Fajl ne postoji: " + imageFile.getAbsolutePath());
                return;
            }

            image = new ImageIcon(imageFile.getAbsolutePath()).getImage();
        } catch (Exception e) {
            System.err.println("HighResolutionImage: Greška pri učitavanju: " + e.getMessage());
        }
    }
}