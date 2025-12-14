package raf.graffito.dsw.state;

import raf.graffito.dsw.gui.swing.command.MoveCommand;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.view.SlideView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public class MoveState implements State {
    private Point lastPoint = null;

    private int startX, startY;

    @Override
    public void mouseClicked(MouseEvent e, SlideView sv) {

    }

    @Override
    public void mouseHoldClick(MouseEvent e, SlideView sv) {
        if (!sv.getSlide().getSelectedElements().isEmpty()) {
            lastPoint = e.getPoint();

            ElementItem el = sv.getSlide().getSelectedElements().get(0);
            startX = el.getX();
            startY = el.getY();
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
        if (lastPoint == null) return;

        ElementItem el = sv.getSlide().getSelectedElements().get(0);

        // ako se ništa nije promenilo – ne pravimo command
        if (startX != el.getX() || startY != el.getY()) {

            MoveCommand cmd = new MoveCommand(
                    sv.getSlide(),
                    el,
                    startX, startY,
                    el.getX(), el.getY()
            );

            MainFrame.getInstance()
                    .getCommandManager()
                    .executeCommand(cmd);
        }

        lastPoint = null;
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e, SlideView sv) {
    }
}