package raf.graffito.dsw.state;

import raf.graffito.dsw.gui.swing.command.DeleteElementCommand;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.view.SlideView;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.List;

public class DeleteState implements State {
    @Override
    public void mouseClicked(MouseEvent e, SlideView sv) {
        Slide slide = sv.getSlide();
        List<ElementItem> toDelete = List.copyOf(sv.getSlide().getSelectedElements());
        for (ElementItem el : toDelete) {
            MainFrame.getInstance()
                    .getCommandManager()
                    .executeCommand(new DeleteElementCommand(slide, el));

        }
        sv.clearSelection();
        sv.repaint();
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
