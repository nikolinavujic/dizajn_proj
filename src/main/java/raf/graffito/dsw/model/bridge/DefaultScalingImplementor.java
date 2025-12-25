package raf.graffito.dsw.model.bridge;

import raf.graffito.dsw.gui.swing.view.MainFrame;

import java.awt.*;

public class DefaultScalingImplementor implements ScalingImplementor {
    @Override
    public void scale(MainFrame frame, double factor) {
        Dimension base = frame.getBaseWindowSize();
        int newWidth = (int) (base.width * factor);
        int newHeight = (int) (base.height * factor);
        frame.setSize(newWidth, newHeight);
        frame.setLocationRelativeTo(null);
        frame.scaleSlides(factor);
    }
}
