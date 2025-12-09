package raf.graffito.dsw.state;

import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.view.SlideView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public class MoveState implements State {
    private Point lastPoint = null;

    @Override
    public void mouseClicked(MouseEvent e, SlideView sv) {
    }

    @Override
    public void mouseHoldClick(MouseEvent e, SlideView sv) {
        if (!sv.getSlide().getSelectedElements().isEmpty()) {
            lastPoint = e.getPoint();
        }
    }

    @Override
    public void mouseDragged(MouseEvent e, SlideView sv) {
        if (lastPoint == null) return;

        int dx = e.getX() - lastPoint.x;
        int dy = e.getY() - lastPoint.y;

        for (ElementItem el : sv.getSlide().getSelectedElements()) {
            el.moveBy(dx, dy);
        }

        lastPoint = e.getPoint();
        sv.repaint();
    }

    @Override
    public void mouseReleased(MouseEvent e, SlideView sv) {
        lastPoint = null;
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e, SlideView sv) {
    }
}