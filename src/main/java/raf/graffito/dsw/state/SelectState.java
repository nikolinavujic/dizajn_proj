package raf.graffito.dsw.state;

import lombok.Getter;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.view.SlideView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

@Getter

public class SelectState implements State {
    private Point startPoint = null;
    private Rectangle selectionRect = null;
    private Point lastDragPoint = null;

    @Override
    public void mouseClicked(MouseEvent e, SlideView sv) {
        ElementItem clicked = sv.getElementAt(e.getX(), e.getY());

        if ((e.getModifiersEx() & MouseEvent.CTRL_DOWN_MASK) != 0) {
            // Ctrl + klik: dodaj/ukloni selekciju
            if (clicked != null) {
                if (sv.getSlide().getSelectedElements().contains(clicked)) {
                    sv.getSlide().getSelectedElements().remove(clicked);
                    clicked.setSelected(false);
                } else {
                    sv.addToSelection(clicked);
                }
            }
        } else {
            sv.getSlide().selectAt(e.getX(), e.getY());
        }
        sv.repaint();
    }

    @Override
    public void mouseHoldClick(MouseEvent e, SlideView sv) {
        ElementItem clicked = sv.getElementAt(e.getX(), e.getY());

        if (clicked != null && sv.getSlide().getSelectedElements().contains(clicked)) {
            lastDragPoint = e.getPoint();
        } else {
            startPoint = e.getPoint();
            selectionRect = new Rectangle();
        }
    }

    @Override
    public void mouseDragged(MouseEvent e, SlideView sv) {
        if (lastDragPoint != null) {
            int dx = e.getX() - lastDragPoint.x;
            int dy = e.getY() - lastDragPoint.y;
            for (ElementItem el : sv.getSlide().getSelectedElements()) {
                el.moveBy(dx, dy);
            }
            lastDragPoint = e.getPoint();
            sv.repaint();
        } else if (startPoint != null) {
            int x = Math.min(startPoint.x, e.getX());
            int y = Math.min(startPoint.y, e.getY());
            int w = Math.abs(startPoint.x - e.getX());
            int h = Math.abs(startPoint.y - e.getY());
            selectionRect.setBounds(x, y, w, h);

            sv.clearSelection();
            for (ElementItem el : sv.getSlide().getElements()) {
                if (selectionRect.intersects(el.getRotatedBounds())) {
                    sv.addToSelection(el);
                }
            }
            sv.repaint();
        }
    }

    @Override
    public void mouseReleased(MouseEvent e, SlideView sv) {
        startPoint = null;
        selectionRect = null;
        lastDragPoint = null;
        sv.repaint();
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e, SlideView sv) {
    }
}
