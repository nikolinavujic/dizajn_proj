package raf.graffito.dsw.controller;

import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.serializer.Json;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.File;

public class SaveTemplateAction extends AbstractGraffAction {

    private static final String TEMPLATE_DIR = "src/main/resources/templates";

    public SaveTemplateAction() {
        putValue(NAME, "Save as Template");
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

        File dir = new File(TEMPLATE_DIR);
        if (!dir.exists()) dir.mkdirs();

        JFileChooser chooser = new JFileChooser(dir);
        if (chooser.showSaveDialog(MainFrame.getInstance()) != JFileChooser.APPROVE_OPTION)
            return;

        File file = chooser.getSelectedFile();

        try {
            Json json = new Json();
            json.saveProject(file, project);

            ApplicationFramework.getInstance()
                    .getMessageGenerator()
                    .generisiPoruku("Šablon uspešno sačuvan.",
                            TipPoruke.OBAVESTENJE);

        } catch (Exception ex) {
            ex.printStackTrace();
            ApplicationFramework.getInstance()
                    .getMessageGenerator()
                    .generisiPoruku("Greška pri čuvanju šablona.",
                            TipPoruke.GRESKA);
        }
    }
}
