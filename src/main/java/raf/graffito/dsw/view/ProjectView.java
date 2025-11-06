package raf.graffito.dsw.view;

import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.observer.ISubscriber;

import javax.swing.*;
import java.awt.*;

public class ProjectView extends JPanel implements ISubscriber {
    private final Project project;
    private Presentation currPresentation;
    private JLabel lblNaziv;
    private JLabel lblTitle;
    private JLabel lblAuthor;

    public ProjectView(Project project, Presentation currPresentation) {
        this.project = project;
        this.currPresentation = currPresentation;
        project.addSubscriber(this);

        setLayout(new GridLayout(3, 1));
        lblNaziv = new JLabel(" - pres: " + (currPresentation != null ? currPresentation.getNaziv() : "-"));
        lblTitle = new JLabel(" - title: " + project.getTitle());
        lblAuthor = new JLabel(" - author: " + project.getAuthor());
        add(lblNaziv);
        add(lblTitle);
        add(lblAuthor);
    }

    @Override
    public void updateState() {
        SwingUtilities.invokeLater(() -> {
            lblNaziv.setText(" - pres: " + (currPresentation != null ? currPresentation.getNaziv() : "-"));
            lblTitle.setText(" - title: " + project.getTitle());
            lblAuthor.setText(" - author: " + project.getAuthor());;
        });
    }
}
