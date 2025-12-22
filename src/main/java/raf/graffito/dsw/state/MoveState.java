package raf.graffito.dsw.state;

import raf.graffito.dsw.gui.swing.command.MoveCommand;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.strategy.Context;
import raf.graffito.dsw.strategy.concretes.MoveStrategy;
import raf.graffito.dsw.view.SlideView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.HashMap;
import java.util.Map;

public class MoveState implements State {

    // mapira svaki selektovani element na njegov Context
    private Map<ElementItem, Context> elementContexts = new HashMap<>();
    private Point startMouse;

    @Override
    public void mouseClicked(MouseEvent e, SlideView sv) {

    }

    @Override
    public void mouseHoldClick(MouseEvent e, SlideView sv) {
        if (sv.getSlide().getSelectedElements().isEmpty()) return;

        startMouse = e.getPoint();
        elementContexts.clear();

        // za svaki selektovani element kreiramo Context
        for (ElementItem el : sv.getSlide().getSelectedElements()) {
            Context ctx = new Context(new MoveStrategy());
            ctx.setStartBounds(new Rectangle(el.getX(), el.getY(), el.getWidth(), el.getHeight()));
            elementContexts.put(el, ctx);
        }
    }

    @Override
    public void mouseDragged(MouseEvent e, SlideView sv) {
        if (elementContexts.isEmpty()) return;

        for (Map.Entry<ElementItem, Context> entry : elementContexts.entrySet()) {
            ElementItem el = entry.getKey();
            Context ctx = entry.getValue();

            ctx.executeStrategy(el, startMouse, e.getPoint());
        }

        sv.repaint();
    }

    @Override
    public void mouseReleased(MouseEvent e, SlideView sv) {
        if (elementContexts.isEmpty()) return;

        for (Map.Entry<ElementItem, Context> entry : elementContexts.entrySet()) {
            ElementItem el = entry.getKey();
            Context ctx = entry.getValue();

            Rectangle start = ctx.getStartBounds();
            int startX = start.x;
            int startY = start.y;
            int endX = el.getX();
            int endY = el.getY();

            if (startX != endX || startY != endY) {
                MoveCommand cmd = new MoveCommand(
                        sv.getSlide(),
                        el,
                        startX, startY,
                        endX, endY
                );

                MainFrame.getInstance()
                        .getCommandManager()
                        .executeCommand(cmd);
            }
        }

        elementContexts.clear();
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e, SlideView sv) {
    }
}
