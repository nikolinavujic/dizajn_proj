package raf.graffito.dsw.state;

import raf.graffito.dsw.view.SlideView;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public class ZoomState implements State {

    @Override
    public void mouseClicked(MouseEvent e, SlideView sv) {

    }

    @Override
    public void mouseHoldClick(MouseEvent e, SlideView sv) {

    }

    @Override
    public void mouseDragged(MouseEvent e, SlideView sv) {

    }

    @Override
    public void mouseReleased(MouseEvent e,SlideView sv) {

    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e, SlideView sv) {
        int rotation = e.getWheelRotation();
        if (rotation == -1) {
            sv.zoomIn();
        } else if (rotation == 1) {
            sv.zoomOut();
        }
    }
}
