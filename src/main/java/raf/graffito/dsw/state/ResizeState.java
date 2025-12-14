package raf.graffito.dsw.state;

import raf.graffito.dsw.gui.swing.command.ResizeCommand;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.view.SlideView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public class ResizeState implements State {

    private ElementItem selected;
    private int activeHandle = -1;
    private int prevX, prevY;

    public static final int MIN_SIZE = 20;

    private int x0, y0, w0, h0;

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
        if (activeHandle == -1) return;

        x0 = selected.getX();
        y0 = selected.getY();
        w0 = selected.getWidth();
        h0 = selected.getHeight();

        prevX = e.getX();
        prevY = e.getY();
    }

    @Override
    public void mouseDragged(MouseEvent e, SlideView sv) {
        if (selected == null || activeHandle == -1) return;

        int dx = e.getX() - prevX;
        int dy = e.getY() - prevY;

        resizeByHandle(selected, activeHandle, dx, dy);

        prevX = e.getX();
        prevY = e.getY();

        sv.repaint();
    }

    @Override
    public void mouseReleased(MouseEvent e, SlideView sv) {
        if (selected == null || activeHandle == -1) return;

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

            MainFrame.getInstance()
                    .getCommandManager()
                    .executeCommand(cmd);
        }

        activeHandle = -1;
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
                new Rectangle(x + w / 2 - s / 2, y - s / 2, s, s),          // T
                new Rectangle(x + w - s / 2, y - s / 2, s, s),              // TR
                new Rectangle(x + w - s / 2, y + h / 2 - s / 2, s, s),      // R
                new Rectangle(x + w - s / 2, y + h - s / 2, s, s),          // BR
                new Rectangle(x + w / 2 - s / 2, y + h - s / 2, s, s),      // B
                new Rectangle(x - s / 2, y + h - s / 2, s, s),              // BL
                new Rectangle(x - s / 2, y + h / 2 - s / 2, s, s)           // L
        };
    }

    private int getHandleAt(int mx, int my, ElementItem el) {
        Rectangle[] handles = getHandleRectsFor(el);
        for (int i = 0; i < handles.length; i++) {
            if (handles[i].contains(mx, my)) return i;
        }
        return -1;
    }

    private void resizeByHandle(ElementItem el, int handle, int dx, int dy) {
        int x = el.getX();
        int y = el.getY();
        int w = el.getWidth();
        int h = el.getHeight();

        switch (handle) {
            case 0: // top-left
                if (w - dx >= MIN_SIZE) el.setX(x + dx);
                el.setWidth(w - dx);
                if (h - dy >= MIN_SIZE) el.setY(y + dy);
                el.setHeight(h - dy);
                break;
            case 1: // top
                if (h - dy >= MIN_SIZE) el.setY(y + dy);
                el.setHeight(h - dy);
                break;
            case 2: // top-right
                if (w + dx >= MIN_SIZE) el.setWidth(w + dx);
                if (h - dy >= MIN_SIZE) el.setY(y + dy);
                el.setHeight(h - dy);
                break;
            case 3: // right
                if (w + dx >= MIN_SIZE) el.setWidth(w + dx);
                break;
            case 4: // bottom-right
                if (w + dx >= MIN_SIZE) el.setWidth(w + dx);
                if (h + dy >= MIN_SIZE) el.setHeight(h + dy);
                break;
            case 5: // bottom
                if (h + dy >= MIN_SIZE) el.setHeight(h + dy);
                break;
            case 6: // bottom-left
                if (w - dx >= MIN_SIZE) el.setX(x + dx);
                el.setWidth(w - dx);
                if (h + dy >= MIN_SIZE) el.setHeight(h + dy);
                break;
            case 7: // left
                if (w - dx >= MIN_SIZE) el.setX(x + dx);
                el.setWidth(w - dx);
                break;
        }
    }
}
