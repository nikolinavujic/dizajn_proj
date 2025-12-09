package raf.graffito.dsw.state;

import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.view.SlideView;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public class DuplicateState implements State {

    @Override
    public void mouseClicked(MouseEvent e, SlideView sv) {
        ElementItem clicked = sv.getElementAt(e.getX(), e.getY());
        if (clicked == null) return;

        try {
            ElementItem clone = (ElementItem) clicked.clone();
            clone.setX(clicked.getX() + 20);
            clone.setY(clicked.getY() + 20);

            sv.getSlide().addElement(clone);

            sv.clearSelection();
            sv.addToSelection(clone);

            sv.repaint();

        } catch (Exception ex) {
            ex.printStackTrace();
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
