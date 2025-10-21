package raf.graffito.dsw.controller;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public abstract class AbstractGraffAction extends AbstractAction{
    protected Icon loadIcon(String path) {
        URL ImageURL = getClass().getResource(path);
        if (ImageURL != null) {
            Image img = new ImageIcon(ImageURL).getImage();
            Image newImg = img.getScaledInstance(30, 30, Image.SCALE_DEFAULT);
            return new ImageIcon(newImg);
        } else {
            System.err.println("File " + path + " not found");
            return null;
        }
    }
}
