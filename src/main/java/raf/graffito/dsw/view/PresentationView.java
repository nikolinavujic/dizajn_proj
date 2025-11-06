package raf.graffito.dsw.view;

import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.observer.ISubscriber;

import javax.swing.*;

public class PresentationView extends JPanel implements ISubscriber {
    private final Presentation presentation;
    private final JTabbedPane tabbedPane;

    public PresentationView(Presentation presentation, JTabbedPane tabbedPane) {
        this.presentation = presentation;
        this.tabbedPane = tabbedPane;
        presentation.addSubscriber(this);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(new JLabel("- pres: " + presentation.getNaziv()));
    }

    public void updateState() {
        SwingUtilities.invokeLater(() -> {
            int index = tabbedPane.indexOfComponent(this);
            if(index != -1){
                tabbedPane.setTitleAt(index, presentation.getNaziv());
            }
        });
    }

    public Presentation getPresentation() {
        return presentation;
    }
}
