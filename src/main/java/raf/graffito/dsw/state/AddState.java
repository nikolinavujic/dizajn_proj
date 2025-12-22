package raf.graffito.dsw.state;

import lombok.Setter;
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


@Setter

public class AddState implements State {

    private String addMode = null; // "image", "logo", "text"
    private File selectedImageFile = null;
    private ImageItem tempImageItem; // privremeni ImageItem sa učitanom slikom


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
                item.setImagePath(selectedImageFile.getAbsolutePath()); // 🔥 postavi path!

                MainFrame.getInstance()
                        .getCommandManager()
                        .executeCommand(new AddElementCommand(slide, item));

                MainFrame.getInstance().getImagePreviewPanel().setSlide(slide);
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
