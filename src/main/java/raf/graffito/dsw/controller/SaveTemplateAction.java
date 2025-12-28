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
    private static final String ICON_PATH = "/images/savetemplate.png";

    public SaveTemplateAction() {
        putValue(NAME, "Save as Template");
        putValue(SHORT_DESCRIPTION, "Save project as template");
        putValue(SMALL_ICON, loadIcon(ICON_PATH));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        GraffTreeItem selected = MainFrame.getInstance().getGraffTree().getSelectedNode();

        if (selected == null || !(selected.getGraffNode() instanceof Project project)) {
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Morate selektovati projekat.", TipPoruke.GRESKA);
            return;
        }

        File templateDir = new File(TEMPLATE_DIR);
        if (!templateDir.exists()) {
            if (!templateDir.mkdirs()) {
                ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Ne mogu da kreiram folder za šablone: " + templateDir.getAbsolutePath(), TipPoruke.GRESKA);
                return;
            }
        }

        JFileChooser chooser = new JFileChooser(templateDir);
        chooser.setDialogTitle("Save Project as Template");
        chooser.setApproveButtonText("Save");

        chooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".json");
            }

            @Override
            public String getDescription() {
                return "Template Files (*.json)";
            }
        });

        String defaultName = project.getTitle().replaceAll("[^a-zA-Z0-9]", "_") + "_template.json";
        chooser.setSelectedFile(new File(templateDir, defaultName));

        if (chooser.showSaveDialog(MainFrame.getInstance()) != JFileChooser.APPROVE_OPTION)
            return;

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".json")) {
            file = new File(file.getAbsolutePath() + ".json");
        }

        if (file.exists()) {
            int response = JOptionPane.showConfirmDialog(
                    MainFrame.getInstance(),
                    "Fajl \"" + file.getName() + "\" već postoji. Da li želite da ga zamenite?",
                    "Potvrda zamene",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (response != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            Json json = new Json();
            json.saveProject(file, project);

            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Šablon uspešno sačuvan.", TipPoruke.OBAVESTENJE);
        } catch (Exception ex) {
            ex.printStackTrace();
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Greška pri čuvanju šablona.", TipPoruke.GRESKA);
        }
    }
}
