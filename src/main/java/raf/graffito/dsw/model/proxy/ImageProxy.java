package raf.graffito.dsw.model.proxy;

import java.awt.Image;

public class ImageProxy implements ImageSource {
    private HighResolutionImage realImage;
    private String imagePath;

    public ImageProxy(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public Image getImage() {
        if (realImage == null) {
            realImage = new HighResolutionImage(imagePath);
        }
        return realImage.getImage();
    }
}
