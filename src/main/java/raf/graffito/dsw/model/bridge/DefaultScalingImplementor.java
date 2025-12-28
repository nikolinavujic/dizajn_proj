package raf.graffito.dsw.model.bridge;

import raf.graffito.dsw.gui.swing.view.MainFrame;

import javax.swing.*;
import java.awt.*;

public class DefaultScalingImplementor implements ScalingImplementor {
    @Override
    public void scale(MainFrame frame, double factor) {
        if (factor == -1) {
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            Dimension baseSize = frame.getBaseWindowSize();

            double widthFactor = (double)screenSize.width / baseSize.width;
            double heightFactor = (double)screenSize.height / baseSize.height;
            double actualFactor = Math.min(widthFactor, heightFactor) * 0.95; // 95% da se vidi ceo

            frame.scaleSlides(actualFactor);

        } else if (factor == 0) {
            frame.setExtendedState(JFrame.NORMAL);
            Dimension base = frame.getBaseWindowSize();
            frame.setSize(base);
            frame.setLocationRelativeTo(null);
            frame.scaleSlides(1.0);

        } else {
            Dimension base = frame.getBaseWindowSize();
            int newWidth = (int) (base.width * factor);
            int newHeight = (int) (base.height * factor);

            frame.setExtendedState(JFrame.NORMAL);
            frame.setSize(newWidth, newHeight);
            frame.setLocationRelativeTo(null);
            frame.scaleSlides(factor);
        }
    }
}