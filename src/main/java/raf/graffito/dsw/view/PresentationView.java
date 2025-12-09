package raf.graffito.dsw.view;

import lombok.Getter;
import raf.graffito.dsw.gui.swing.tree.GraffTree;
import raf.graffito.dsw.gui.swing.tree.GraffTreeImpl;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.observer.ISubscriber;

import javax.swing.*;
import java.awt.*;

@Getter
public class PresentationView extends JPanel implements ISubscriber {
    private final Presentation presentation;
    private final JTabbedPane tabbedPane;
    private JPanel slidesPanel;
    private SlideView currentSlideView;

    public PresentationView(Presentation presentation, JTabbedPane tabbedPane) {
        this.presentation = presentation;
        this.tabbedPane = tabbedPane;
        presentation.addSubscriber(this);
        setLayout(new BorderLayout());

        slidesPanel = new JPanel();
        slidesPanel.setLayout(new BoxLayout(slidesPanel, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(slidesPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);

        for (GraffNode node : presentation.getChildren()) {
            if (node instanceof Slide slide) {
                addSlideView(slide);
            }
        }
    }

    public void showSlide(Slide slide) {
        slidesPanel.removeAll();

        SlideView sv = new SlideView(slide);
        slide.addSubscriber(sv);

        sv.setTree((GraffTreeImpl) MainFrame.getInstance().getGraffTree());

        slidesPanel.add(sv);

        slidesPanel.revalidate();
        slidesPanel.repaint();

        currentSlideView = sv;
        MainFrame.getInstance().setSlideView(sv);
    }

    private void addSlideView(Slide slide) {
        SlideView sv = new SlideView(slide);
        slide.addSubscriber(sv);

        GraffTree tree = MainFrame.getInstance().getGraffTree();
        sv.setTree((GraffTreeImpl) tree);

        slidesPanel.add(sv);
        slidesPanel.revalidate();
        slidesPanel.repaint();

        currentSlideView = sv;
        MainFrame.getInstance().setSlideView(sv);

        GraffTreeImpl treeImpl = (GraffTreeImpl) tree;
        GraffTreeItem selected = treeImpl.getSelectedNode();

        if (selected != null && selected.getGraffNode() instanceof Presentation) {
            treeImpl.addChildToTree(selected, slide);
        }
    }


    @Override
    public void updateState() {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = MainFrame.getInstance();

            int index = frame.getTabbedPane().indexOfComponent(this);
            if (index != -1) {
                frame.getTabbedPane().setTitleAt(index, presentation.getNaziv());
            }

            if (frame.getTabbedPane().getSelectedComponent() == this) {
                frame.getLblPrez().setText(" - Presentation: " + presentation.getNaziv());

                if (presentation.getParent() instanceof raf.graffito.dsw.model.structures.Project proj) {
                    frame.getLblProj().setText(" - Project: " + proj.getTitle());
                    frame.getLblAuthor().setText(" - Author: " + proj.getAuthor());
                }
            }
        });
    }
}
