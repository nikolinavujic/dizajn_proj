package raf.graffito.dsw.view;

import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.observer.ISubscriber;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.prototype.ImageItem;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class ImagePreviewPanel extends JPanel implements ISubscriber {

    private Slide slide;

    public ImagePreviewPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(245, 245, 245));
    }

    public void setSlide(Slide newSlide) {

        // 🔥 ODJAVA SA STAROG SLAJDA
        if (this.slide != null) {
            this.slide.removeSubscriber(this);
        }

        this.slide = newSlide;

        // 🔥 TOTALNI RESET UI-a
        removeAll();

        if (this.slide != null) {
            this.slide.addSubscriber(this);
            rebuildFromSlide();
        }

        revalidate();
        repaint();
    }

    private void rebuildFromSlide() {
        removeAll();

        if (slide == null) return;

        // Sprečava dodavanje istih slika
        java.util.Set<Image> alreadyAddedImages = new java.util.HashSet<>();

        for (ElementItem el : slide.getElements()) {
            if (el instanceof ImageItem imgItem) {
                Image img = imgItem.getImage();
                if (img == null) continue; // preskoči element bez slike
                if (!alreadyAddedImages.contains(img)) {
                    add(createThumbnail(imgItem));
                    alreadyAddedImages.add(img);
                }
            }
        }

        revalidate();
        repaint();
    }


    private JComponent createThumbnail(ImageItem imgItem) {
        Image img = imgItem.getImage();

        if (img == null) {
            // opcionalno: napravi placeholder sliku
            img = new BufferedImage(90, 70, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = (Graphics2D) img.getGraphics();
            g2.setColor(Color.LIGHT_GRAY);
            g2.fillRect(0, 0, 90, 70);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("No Image", 10, 35);
            g2.dispose();
        } else {
            img = img.getScaledInstance(90, 70, Image.SCALE_SMOOTH);
        }

        JLabel lbl = new JLabel(new ImageIcon(img));
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        lbl.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        return lbl;
    }

    @Override
    public void updateState() {
        SwingUtilities.invokeLater(this::rebuildFromSlide);
    }
}
