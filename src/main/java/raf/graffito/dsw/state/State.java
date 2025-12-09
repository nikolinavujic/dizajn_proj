package raf.graffito.dsw.state;

import raf.graffito.dsw.view.SlideView;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public interface State {
    void mouseClicked(MouseEvent e, SlideView sv);

    void mouseHoldClick(MouseEvent e, SlideView sv);

    void mouseDragged(MouseEvent e, SlideView sv);

    void mouseReleased(MouseEvent e, SlideView sv);

    void mouseWheelMoved(MouseWheelEvent e, SlideView sv);

    default void onEnter(SlideView sv) {
    }

    default void onExit(SlideView sv) {
    }
}
