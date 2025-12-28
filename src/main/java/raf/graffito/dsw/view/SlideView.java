package raf.graffito.dsw.view;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.gui.swing.tree.GraffTreeImpl;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.space.AreaSumSpaceCheckStrategy;
import raf.graffito.dsw.model.space.PixelMatrixSpaceCheckStrategy;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.observer.ISubscriber;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.prototype.TextItem;
import raf.graffito.dsw.state.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class SlideView extends JPanel implements ISubscriber {
    private double zoom = 1.0;
    private final Slide slide;

    private StateManager stateManager;
    private State currentState;

    private JTextField inlineEditor = null;
    private TextItem editingTextItem = null;
    private GraffTreeImpl tree;

    private JPanel overlayPanel;
    private JButton btnRotateLeft;
    private JButton btnRotateRight;

    private final Set<ElementItem> syncedElements = new HashSet<>();

    public SlideView(Slide slide) {
        this.slide = slide;
        if (!slide.getSubscribers().contains(this)) {
            slide.addSubscriber(this);
        }
        stateManager = new StateManager();
        currentState = stateManager.getCurrentState();

        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.WHITE);
        setLayout(null);

        initMouseListeners();
        initOverlayPanel();
    }

    private void initMouseListeners() {
        addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                if (inlineEditor != null) commitInlineEditor();

                currentState = stateManager.getCurrentState();
                if (currentState != null) currentState.mouseHoldClick(e, SlideView.this);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (inlineEditor != null) commitInlineEditor();

                if (e.getClickCount() == 2) {
                    ElementItem el = getElementAt(e.getX(), e.getY());
                    if (el instanceof TextItem ti) startTextEditing(ti);
                }

                currentState = stateManager.getCurrentState();
                if (currentState != null) currentState.mouseClicked(e, SlideView.this);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                currentState = stateManager.getCurrentState();
                if (currentState != null) currentState.mouseReleased(e, SlideView.this);
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                currentState = stateManager.getCurrentState();
                if (currentState != null) currentState.mouseDragged(e, SlideView.this);
            }
        });

        addMouseWheelListener(e -> {
            currentState = stateManager.getCurrentState();
            if (currentState != null) currentState.mouseWheelMoved(e, SlideView.this);
        });
    }

    public ElementItem getElementAt(int x, int y) {
        for (int i = slide.getElements().size() - 1; i >= 0; i--) {
            ElementItem el = slide.getElements().get(i);
            if (el.containsPoint(x, y, zoom)) return el;
        }
        return null;
    }

    private void commitInlineEditor() {
        if (inlineEditor == null || editingTextItem == null) return;

        editingTextItem.setText(inlineEditor.getText());
        remove(inlineEditor);
        inlineEditor = null;
        editingTextItem = null;

        revalidate();
        repaint();
    }

    public void startTextEditing(TextItem item) {
        commitInlineEditor();

        editingTextItem = item;

        inlineEditor = new JTextField(item.getText());
        inlineEditor.setBounds(item.getX(), item.getY(),
                Math.max(80, item.getWidth()), Math.max(20, item.getHeight()));

        add(inlineEditor);
        inlineEditor.requestFocusInWindow();
        inlineEditor.selectAll();

        inlineEditor.addActionListener(e -> commitInlineEditor());
        inlineEditor.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                commitInlineEditor();
            }
        });
    }

    private void initOverlayPanel() {
        overlayPanel = new JPanel(null);
        overlayPanel.setOpaque(false);
        overlayPanel.setBounds(10, 10, 140, 40);
        overlayPanel.setVisible(false);

        btnRotateLeft = new JButton("-90\u00B0");
        btnRotateRight = new JButton("+90\u00B0");

        btnRotateLeft.setBounds(0, 0, 60, 30);
        btnRotateRight.setBounds(70, 0, 60, 30);

        btnRotateLeft.addActionListener(e -> {
            if (stateManager.getCurrentState() instanceof RotateState rs) {
                rs.rotateSelectedLeft(this);
                for (ElementItem el : slide.getSelectedElements()) {
                    System.out.println("Rotacija nakon -90°: " + el.getRotation() + "°");
                }
            }
        });

        btnRotateRight.addActionListener(e -> {
            if (stateManager.getCurrentState() instanceof RotateState rs) {
                rs.rotateSelectedRight(this);
                for (ElementItem el : slide.getSelectedElements()) {
                    System.out.println("Rotacija nakon +90°: " + el.getRotation() + "°");
                }
            }
        });

        overlayPanel.add(btnRotateLeft);
        overlayPanel.add(btnRotateRight);

        add(overlayPanel);
    }

    public void showOverlay() {
        if (overlayPanel != null) overlayPanel.setVisible(true);
        repaint();
    }

    public void hideOverlay() {
        if (overlayPanel != null) overlayPanel.setVisible(false);
        repaint();
    }

    public void clearSelection() {
        slide.clearSelection();
    }

    public void addToSelection(ElementItem el) {
        slide.addToSelection(el);
    }

    public void zoomIn() {
        zoom = Math.min(zoom * 1.1, 6);
        repaint();
    }

    public void zoomOut() {
        zoom = Math.max(zoom / 1.1, 0.3);
        repaint();
    }

    public void setSpaceCheckStrategy(String strategyType) {
        switch (strategyType.toLowerCase()) {
            case "pixelmatrix" -> slide.getSpaceContext().setStrategy(new PixelMatrixSpaceCheckStrategy());
            case "areasum" -> slide.getSpaceContext().setStrategy(new AreaSumSpaceCheckStrategy());
            default -> slide.getSpaceContext().setStrategy(new AreaSumSpaceCheckStrategy());
        }
    }

    private void drawHandles(Graphics2D g2, ElementItem el) {
        if (!(stateManager.getCurrentState() instanceof ResizeState)) return;

        ResizeState resizeState = (ResizeState) stateManager.getCurrentState();
        Rectangle[] handles = resizeState.getHandleRectsFor(el); // lokalni handle-i

        g2.setColor(Color.BLUE);
        g2.setStroke(new BasicStroke(2));

        AffineTransform originalTransform = g2.getTransform();

        double cx = el.getX() + el.getWidth() / 2.0;
        double cy = el.getY() + el.getHeight() / 2.0;

        g2.rotate(Math.toRadians(el.getRotation()), cx, cy);

        for (Rectangle handle : handles) {
            g2.fill(handle);
            g2.draw(handle);
        }

        g2.setTransform(originalTransform);
    }

    @Override
    public void updateState() {
        if (tree != null) {
            List<ElementItem> current = slide.getElements();

            for (ElementItem el : current) {
                if (!syncedElements.contains(el)) {
                    syncedElements.add(el);
                    tree.addElementNode(slide, el);
                }
            }

            Set<ElementItem> toRemove = new HashSet<>();
            for (ElementItem known : syncedElements) {
                if (!current.contains(known)) {
                    toRemove.add(known);
                }
            }

            for (ElementItem rem : toRemove) {
                tree.removeElementNode(rem);
                syncedElements.remove(rem);
            }
        }

        revalidate();
        repaint();

        MainFrame mf = MainFrame.getInstance();

        if (mf.getTabbedPane().getSelectedComponent() == this) {
            int idx = mf.getTabbedPane().indexOfComponent(this);
            if (idx != -1) {
                mf.getTabbedPane().setTitleAt(idx, slide.getNaziv());
            }

            if (slide.getParent() instanceof Project) {
                mf.updateDpPanel(slide);
            } else if (slide.getParent() instanceof Presentation pres) {
                mf.updateDpPanel(pres);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        AffineTransform old = g2.getTransform();
        g2.scale(zoom, zoom);

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.0f / (float) zoom));
        g2.drawRect(0, 0, slide.getWidth(), slide.getHeight());

        for (ElementItem el : slide.getElements()) {
            el.draw(g2, zoom);
        }

        if (currentState instanceof ResizeState rs) {
            for (ElementItem el : slide.getSelectedElements()) {
                Graphics2D gRot = (Graphics2D) g2.create();

                double cx = el.getX() + el.getWidth() / 2.0;
                double cy = el.getY() + el.getHeight() / 2.0;

                gRot.rotate(Math.toRadians(el.getRotation()), cx, cy);

                Rectangle[] handles = rs.getHandleRectsFor(el);

                gRot.setColor(Color.ORANGE);
                for (Rectangle h : handles) {
                    gRot.fillRect(h.x, h.y, h.width, h.height);
                }

                gRot.dispose();
            }
        }

        if (stateManager.getCurrentState() instanceof SelectState s) {
            Rectangle r = s.getSelectionRect();
            if (r != null) {
                Graphics2D g3 = (Graphics2D) g.create();
                g3.setColor(new Color(0, 0, 255, 50));
                g3.fillRect(r.x, r.y, r.width, r.height);
                g3.setColor(Color.YELLOW);
                g3.drawRect(r.x, r.y, r.width, r.height);
                g3.dispose();
            }
        }

        if (stateManager.getCurrentState() instanceof ResizeState) {
            for (ElementItem el : slide.getSelectedElements()) {
                drawHandles(g2, el);
            }
        }

        g2.setTransform(old);
    }
}
