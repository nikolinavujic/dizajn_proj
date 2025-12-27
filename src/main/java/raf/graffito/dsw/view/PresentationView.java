package raf.graffito.dsw.view;

import lombok.Getter;
import raf.graffito.dsw.gui.swing.tree.GraffTreeImpl;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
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
    }

    public void showSlide(Slide slide) {
        slidesPanel.removeAll();

        SlideView sv = new SlideView(slide);

        // Add subscriber only once
        if (!slide.getSubscribers().contains(sv)) {
            slide.addSubscriber(sv);
        }

        // FIX: Do NOT update DP panel here when showing slide in presentation
        // The DP panel should stay with presentation info

        sv.setTree((GraffTreeImpl) MainFrame.getInstance().getGraffTree());

        slidesPanel.add(sv, BorderLayout.CENTER);
        slidesPanel.revalidate();
        slidesPanel.repaint();

        currentSlideView = sv;
        MainFrame.getInstance().setSlideView(sv);

        // FIX: Update image preview but not DP panel
        MainFrame.getInstance().getImagePreviewPanel().setSlide(slide);
    }

    @Override
    public void updateState() {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = MainFrame.getInstance();

            int index = frame.getTabbedPane().indexOfComponent(this);
            if (index != -1) {
                frame.getTabbedPane().setTitleAt(index, presentation.getNaziv());
            }

            if (frame.getTabbedPane().getSelectedComponent() == this && !(frame.getTabbedPane().getSelectedComponent() instanceof SlideView)) {
                frame.getLblTab().setText(" - Presentation: " + presentation.getNaziv());

                if (presentation.getParent() instanceof Project proj) {
                    frame.getLblProj().setText(" - Project: " + proj.getTitle());
                    frame.getLblAuthor().setText(" - Author: " + proj.getAuthor());
                }
            }
        });
    }
}
