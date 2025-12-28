package raf.graffito.dsw.state;

import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.command.AddElementCommand;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.prototype.ImageItem;
import raf.graffito.dsw.prototype.TextItem;
import raf.graffito.dsw.view.SlideView;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;

public class CopyState implements State {

    @Override
    public void mouseClicked(MouseEvent e, SlideView sv) {
        if (sv.getSlide().getSelectedElements().isEmpty()) {
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Nijedan element nije selektovan za kopiranje.", TipPoruke.GRESKA);
            return;
        }

        Slide slide = sv.getSlide();
        List<ElementItem> toCopy = new ArrayList<>(sv.getSlide().getSelectedElements());
        List<ElementItem> copiedItems = new ArrayList<>();

        for (ElementItem original : toCopy) {
            try {
                ElementItem clone;

                if (original instanceof ImageItem imgOriginal) {
                    ImageItem imgClone = new ImageItem(
                            imgOriginal.getType(),
                            slide,
                            imgOriginal.getX() + 20,
                            imgOriginal.getY() + 20,
                            imgOriginal.getWidth(),
                            imgOriginal.getHeight(),
                            imgOriginal.getRotation()
                    );

                    imgClone.setImagePath(imgOriginal.getImagePath());

                    if (imgOriginal.getImagePath() != null) {
                        imgClone.loadImage();
                    }

                    clone = imgClone;

                } else if (original instanceof TextItem textOriginal) {
                    TextItem textClone = new TextItem(
                            textOriginal.getType(),
                            slide,
                            textOriginal.getX() + 20,
                            textOriginal.getY() + 20,
                            textOriginal.getWidth(),
                            textOriginal.getHeight(),
                            textOriginal.getRotation()
                    );
                    textClone.setText(textOriginal.getText());
                    clone = textClone;

                } else {
                    clone = (ElementItem) original.clone();
                    clone.setX(original.getX() + 20);
                    clone.setY(original.getY() + 20);
                }

                clone.setSlide(slide);

                if (!slide.getSpaceContext().checkSpace(slide, clone)) {
                    ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Nema dovoljno prostora za kopiranje elementa: " + original.getType(), TipPoruke.GRESKA);
                    continue;
                }

                MainFrame.getInstance().getCommandManager().executeCommand(new AddElementCommand(slide, clone));

                copiedItems.add(clone);

            } catch (Exception ex) {
                ex.printStackTrace();
                ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Greška pri kopiranju elementa: " + ex.getMessage(), TipPoruke.GRESKA);
            }
        }

        if (!copiedItems.isEmpty()) {
            sv.clearSelection();
            for (ElementItem copied : copiedItems) {
                sv.addToSelection(copied);
            }
        }

        slide.notifySubscribers();
        sv.repaint();

        if (!copiedItems.isEmpty()) {
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Elementi uspešno kopirani.", TipPoruke.OBAVESTENJE);
        }
    }

    @Override
    public void mouseHoldClick(MouseEvent e, SlideView sv) {
    }

    @Override
    public void mouseDragged(MouseEvent e, SlideView sv) {
    }

    @Override
    public void mouseReleased(MouseEvent e, SlideView sv) {
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e, SlideView sv) {
    }
}
