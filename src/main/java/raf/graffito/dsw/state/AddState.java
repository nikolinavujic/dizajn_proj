package raf.graffito.dsw.state;

import raf.graffito.dsw.gui.swing.command.AddElementCommand;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ImageItem;
import raf.graffito.dsw.prototype.LogoItem;
import raf.graffito.dsw.prototype.TextItem;
import raf.graffito.dsw.view.SlideView;

import javax.swing.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.io.File;

public class AddState implements State {

    private String addMode = null; // "image", "logo", "text"
    private File selectedImageFile = null;

    public void selectAddMode(JFrame parent) {
        String[] options = {"Slika", "Logo", "Tekst"};
        int choice = JOptionPane.showOptionDialog(
                parent,
                "Šta želiš da dodaš?",
                "Dodaj element",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == 0) { // Slika
            addMode = "image";
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
                selectedImageFile = fc.getSelectedFile();
            } else {
                addMode = null;
            }
        } else if (choice == 1) { // Logo
            addMode = "logo";
        } else if (choice == 2) { // Tekst
            addMode = "text";
        }
    }

    @Override
    public void mouseClicked(MouseEvent e, SlideView sv) {
        if (addMode == null) return;

        Slide slide = sv.getSlide();
        int x = e.getX();
        int y = e.getY();

        switch (addMode) {
            case "image" -> {
                if (selectedImageFile == null) return;
                ImageItem item = new ImageItem("Image", slide, x, y, 150, 120, 0);
                item.setImage(new ImageIcon(selectedImageFile.getAbsolutePath()).getImage());
                MainFrame.getInstance()
                        .getCommandManager()
                        .executeCommand(new AddElementCommand(slide, item));
            }
            case "logo" -> {
                LogoItem logo = new LogoItem("Logo", slide, x, y, 120, 100, 0);
                MainFrame.getInstance()
                        .getCommandManager()
                        .executeCommand(new AddElementCommand(slide, logo));
            }
            case "text" -> {
                TextItem textItem = new TextItem("Text", slide, x, y, 200, 60, 0);
                MainFrame.getInstance()
                        .getCommandManager()
                        .executeCommand(new AddElementCommand(slide, textItem));
                sv.startTextEditing(textItem); // odmah TextField
            }
        }
        slide.notifySubscribers();
        sv.repaint();
    }

    @Override
    public void mouseHoldClick(MouseEvent e, raf.graffito.dsw.view.SlideView sv) {

    }

    @Override
    public void mouseDragged(MouseEvent e, raf.graffito.dsw.view.SlideView sv) {

    }

    @Override
    public void mouseReleased(MouseEvent e, raf.graffito.dsw.view.SlideView sv) {

    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e, raf.graffito.dsw.view.SlideView sv) {

    }
}
