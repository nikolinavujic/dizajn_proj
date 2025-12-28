package raf.graffito.dsw.state;

import raf.graffito.dsw.gui.swing.command.ResizeCommand;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.strategy.Context;
import raf.graffito.dsw.strategy.HandlePosition;
import raf.graffito.dsw.strategy.concretes.ResizeStrategy;
import raf.graffito.dsw.view.SlideView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;

public class ResizeState implements State {
    private ElementItem selected;
    private HandlePosition activeHandle = HandlePosition.NONE;
    private int x0, y0, w0, h0;
    private Point startMouse;

    private Context ctx = new Context(new ResizeStrategy());

    public static final int MIN_SIZE = 20;

    @Override
    public void mouseClicked(MouseEvent e, SlideView sv) {
        selected = sv.getSlide().getSingleSelected();
        sv.repaint();
    }

    @Override
    public void mouseHoldClick(MouseEvent e, SlideView sv) {
        selected = sv.getSlide().getSingleSelected();
        if (selected == null) return;

        activeHandle = getHandleAt(e.getX(), e.getY(), selected);
        if (activeHandle == HandlePosition.NONE) return;

        x0 = selected.getX();
        y0 = selected.getY();
        w0 = selected.getWidth();
        h0 = selected.getHeight();

        startMouse = e.getPoint();

        ctx.setStartBounds(new Rectangle(x0, y0, w0, h0));
        ctx.setHandle(activeHandle);
    }


    @Override
    public void mouseDragged(MouseEvent e, SlideView sv) {
        if (selected == null || activeHandle == HandlePosition.NONE) return;

        ctx.executeStrategy(selected, startMouse, e.getPoint());
        sv.repaint();
    }


    @Override
    public void mouseReleased(MouseEvent e, SlideView sv) {
        if (selected == null || activeHandle == HandlePosition.NONE) return;

        if (x0 != selected.getX() ||
                y0 != selected.getY() ||
                w0 != selected.getWidth() ||
                h0 != selected.getHeight()) {

            ResizeCommand cmd = new ResizeCommand(
                    sv.getSlide(),
                    selected,
                    x0, y0, w0, h0,
                    selected.getX(),
                    selected.getY(),
                    selected.getWidth(),
                    selected.getHeight()
            );

            MainFrame.getInstance().getCommandManager().executeCommand(cmd);
        }

        activeHandle = HandlePosition.NONE;
    }


    @Override
    public void mouseWheelMoved(MouseWheelEvent e, SlideView sv) {
    }

    public Rectangle[] getHandleRectsFor(ElementItem el) {
        int x = el.getX();
        int y = el.getY();
        int w = el.getWidth();
        int h = el.getHeight();
        int s = MIN_SIZE;

        return new Rectangle[]{
                new Rectangle(x - s / 2, y - s / 2, s, s),                  // TL
                new Rectangle(x + w / 2 - s / 2, y - s / 2, s, s),           // T
                new Rectangle(x + w - s / 2, y - s / 2, s, s),             // TR
                new Rectangle(x + w - s / 2, y + h / 2 - s / 2, s, s),       // R
                new Rectangle(x + w - s / 2, y + h - s / 2, s, s),         // BR
                new Rectangle(x + w / 2 - s / 2, y + h - s / 2, s, s),       // B
                new Rectangle(x - s / 2, y + h - s / 2, s, s),             // BL
                new Rectangle(x - s / 2, y + h / 2 - s / 2, s, s)            // L
        };
    }

    private HandlePosition getHandleAt(int mx, int my, ElementItem el) {
        Rectangle[] handles = getHandleRectsFor(el);

        Point2D clickedPoint = new Point2D.Double(mx, my);

        AffineTransform inverseTransform = new AffineTransform();
        double cx = el.getX() + el.getWidth() / 2.0;
        double cy = el.getY() + el.getHeight() / 2.0;

        if (el.getRotation() != 0) {
            inverseTransform.rotate(Math.toRadians(-el.getRotation()), cx, cy);
            clickedPoint = inverseTransform.transform(clickedPoint, null);
        }

        int localX = (int) clickedPoint.getX();
        int localY = (int) clickedPoint.getY();

        if (handles[0].contains(localX, localY)) return HandlePosition.NORTH_WEST;
        if (handles[1].contains(localX, localY)) return HandlePosition.NORTH;
        if (handles[2].contains(localX, localY)) return HandlePosition.NORTH_EAST;
        if (handles[3].contains(localX, localY)) return HandlePosition.EAST;
        if (handles[4].contains(localX, localY)) return HandlePosition.SOUTH_EAST;
        if (handles[5].contains(localX, localY)) return HandlePosition.SOUTH;
        if (handles[6].contains(localX, localY)) return HandlePosition.SOUTH_WEST;
        if (handles[7].contains(localX, localY)) return HandlePosition.WEST;

        return HandlePosition.NONE;
    }
}
