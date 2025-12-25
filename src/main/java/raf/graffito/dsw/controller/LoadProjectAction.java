package raf.graffito.dsw.controller;
import com.sun.tools.javac.Main;
import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.gui.swing.tree.GraffTreeImpl;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.model.structures.Workspace;
import raf.graffito.dsw.serializer.ProjectSerializer;
import raf.graffito.dsw.serializer.Json;

import javax.swing.*;
import javax.swing.tree.DefaultTreeModel;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;

public class LoadProjectAction extends AbstractGraffAction {

    private static final String ICON_PATH = "/images/load-icon.png";
    private static final String ACTION_NAME = "Load Project";


    public LoadProjectAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_L, ActionEvent.CTRL_MASK));
        putValue(SMALL_ICON, loadIcon(ICON_PATH));
        putValue(NAME, ACTION_NAME);
        putValue(SHORT_DESCRIPTION, ACTION_NAME);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(MainFrame.getInstance()) != JFileChooser.APPROVE_OPTION)
            return;

        File file = chooser.getSelectedFile();

        // Proveri da li fajl postoji
        if (!file.exists()) {
            ApplicationFramework.getInstance()
                    .getMessageGenerator()
                    .generisiPoruku(
                            "Fajl ne postoji: " + file.getAbsolutePath(),
                            TipPoruke.GRESKA
                    );
            return;
        }

        try {
            Json json = new Json();
            Project project = json.loadProject(file);
            project.setFilePath(file.getAbsolutePath());

            if (project == null) {
                ApplicationFramework.getInstance()
                        .getMessageGenerator()
                        .generisiPoruku("Neispravan fajl projekta.",
                                TipPoruke.GRESKA);
                return;
            }

            Workspace ws = ApplicationFramework.getInstance()
                    .getGraffRepository()
                    .getWorkspace();

            // --------------------------------
            // PROVERA DA LI VEĆ POSTOJI
            // --------------------------------
            for (GraffNode child : ws.getChildren()) {
                if (child instanceof Project p &&
                        p.getTitle().equals(project.getTitle())) {

                    ApplicationFramework.getInstance()
                            .getMessageGenerator()
                            .generisiPoruku("Projekat je već učitan.",
                                    TipPoruke.GRESKA);
                    return;
                }
            }

            project.setParent(null); // ako Workspace čuva parent, može biti null
            ws.getChildren().add(project);

            // --------------------------------
            // DODAJ U TREE
            // --------------------------------
            GraffTreeImpl tree =
                    (GraffTreeImpl) MainFrame.getInstance().getGraffTree();

            tree.addLoadedProject(project);

            ApplicationFramework.getInstance()
                    .getMessageGenerator()
                    .generisiPoruku(
                            "Projekat uspešno učitan.",
                            TipPoruke.OBAVESTENJE
                    );
        } catch (Exception ex) {
            ex.printStackTrace();
            ApplicationFramework.getInstance()
                    .getMessageGenerator()
                    .generisiPoruku(
                            "Greška pri učitavanju projekta.",
                            TipPoruke.GRESKA
                    );
        }
    }
}
