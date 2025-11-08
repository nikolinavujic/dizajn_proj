package raf.graffito.dsw.controller;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public abstract class AbstractGraffAction extends AbstractAction {

    public Icon loadIcon(String path) {
        URL imageURL = getClass().getResource(path);
        if (imageURL != null) {
            return new ImageIcon(scaleImg(new ImageIcon(imageURL).getImage(), 30, 30));
        } else {
            System.err.println("File " + path + " not found");
            return null;
        }
    }

    private Image scaleImg(Image image, int width, int height) {
        return image.getScaledInstance(width, height, Image.SCALE_DEFAULT);
    }
}
