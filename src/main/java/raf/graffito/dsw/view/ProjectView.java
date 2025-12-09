package raf.graffito.dsw.view;

import raf.graffito.dsw.gui.swing.tree.GraffTreeImpl;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.observer.ISubscriber;

import javax.swing.*;
import java.awt.*;

public class ProjectView extends JPanel implements ISubscriber {
    private final Project project;

    public ProjectView(Project project) {
        this.project = project;
        project.addSubscriber(this);
        for (GraffNode child : project.getChildren()) {
            if (child instanceof Presentation pres) {
                pres.addSubscriber(new PresentationView(pres, MainFrame.getInstance().getTabbedPane()));
            }
        }
    }

    @Override
    public void updateState() {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = MainFrame.getInstance();
            for (int i = 0; i < frame.getTabbedPane().getTabCount(); i++) {
                Component comp = frame.getTabbedPane().getComponentAt(i);
                if (comp instanceof PresentationView pv) {
                    Presentation pres = pv.getPresentation();
                    if (pres.getParent() == project) {
                        frame.getTabbedPane().setTitleAt(i, pres.getNaziv());
                    }
                }
            }
            Component selComp = frame.getTabbedPane().getSelectedComponent();
            if (selComp instanceof PresentationView pv && pv.getPresentation().getParent() == project) {
                frame.getLblPrez().setText(" - Presentation: " + pv.getPresentation().getNaziv());
                frame.getLblProj().setText(" - Project: " + project.getTitle());
                frame.getLblAuthor().setText(" - Author: " + project.getAuthor());
            }
        });
    }
}
