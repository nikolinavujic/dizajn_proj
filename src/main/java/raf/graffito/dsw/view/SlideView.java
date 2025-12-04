package raf.graffito.dsw.view;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.observer.ISubscriber;
import raf.graffito.dsw.state.State;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

@Getter
@Setter

public class SlideView extends JPanel implements ISubscriber {
    private final Slide slide;
    private State currentState;
    private double zoom;

    public SlideView(Slide slide) {
        this.slide = slide;
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (currentState != null)
                    currentState.mouseHoldClick(e, SlideView.this);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (currentState != null)
                    currentState.mouseReleased(e,SlideView.this);
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (currentState != null)
                    currentState.mouseDragged(e,SlideView.this);
            }
        });
    }

    public void zoomIn(){
        setZoom(zoom*1.5);
    }

    public void zoomOut(){
        setZoom(zoom/1.5);
    }

    @Override
    public void updateState() {

    }
}
