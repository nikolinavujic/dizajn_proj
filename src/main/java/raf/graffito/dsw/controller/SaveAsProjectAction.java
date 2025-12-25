package raf.graffito.dsw.controller;
import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.serializer.Json;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;

public class SaveAsProjectAction extends AbstractGraffAction {

    private static final String ICON_PATH = "/images/save-as.png";
    private static final String ACTION_NAME = "Save as for project";


    public SaveAsProjectAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_Q, ActionEvent.CTRL_MASK)); //Q je placeholder
        putValue(SMALL_ICON, loadIcon(ICON_PATH));
        putValue(NAME, ACTION_NAME);
        putValue(SHORT_DESCRIPTION, ACTION_NAME);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        GraffTreeItem selected =
                MainFrame.getInstance().getGraffTree().getSelectedNode();

        if (selected == null || !(selected.getGraffNode() instanceof Project project)) {
            ApplicationFramework.getInstance()
                    .getMessageGenerator()
                    .generisiPoruku("Morate selektovati projekat.",
                            TipPoruke.GRESKA);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(MainFrame.getInstance()) != JFileChooser.APPROVE_OPTION)
            return;

        File file = chooser.getSelectedFile();

        try {
            Json json = new Json();
            json.saveProject(file, project);

            project.setFilePath(file.getAbsolutePath());

            ApplicationFramework.getInstance()
                    .getMessageGenerator()
                    .generisiPoruku("Projekat uspešno sačuvan.",
                            TipPoruke.OBAVESTENJE);

        } catch (Exception ex) {
            ex.printStackTrace();
            ApplicationFramework.getInstance()
                    .getMessageGenerator()
                    .generisiPoruku("Greška pri snimanju projekta.",
                            TipPoruke.GRESKA);
        }
    }
}

