package raf.graffito.dsw.state;

import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.view.SlideView;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public class RotateState implements State {

    @Override
    public void mouseClicked(MouseEvent e, SlideView sv) {
        ElementItem el = sv.getElementAt(e.getX(), e.getY());

        if (el != null) {
            if (!sv.getSlide().getSelectedElements().contains(el)) {
                sv.clearSelection();
                sv.addToSelection(el);
            }
            sv.showOverlay();
        } else {
            sv.clearSelection();
            sv.hideOverlay();
        }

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

    public void rotateSelectedLeft(SlideView sv) {
        for (ElementItem el : sv.getSlide().getSelectedElements()) {
            el.setRotation(el.getRotation() - 90);
        }
        sv.repaint();
    }

    public void rotateSelectedRight(SlideView sv) {
        for (ElementItem el : sv.getSlide().getSelectedElements()) {
            el.setRotation(el.getRotation() + 90);
        }
        sv.repaint();
    }
}
