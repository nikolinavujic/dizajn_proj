package raf.graffito.dsw.controller;

import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.gui.swing.tree.GraffTreeImpl;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.serializer.Json;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.File;

public class LoadTemplateAction extends AbstractGraffAction {

    private static final String TEMPLATE_DIR = "src/main/resources/templates";

    public LoadTemplateAction() {
        putValue(NAME, "Load Template");
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        GraffTreeItem selected =
                MainFrame.getInstance().getGraffTree().getSelectedNode();

        if (selected == null || !(selected.getGraffNode() instanceof Project targetProject)) {
            ApplicationFramework.getInstance()
                    .getMessageGenerator()
                    .generisiPoruku("Morate selektovati projekat.",
                            TipPoruke.GRESKA);
            return;
        }

        JFileChooser chooser = new JFileChooser(new File(TEMPLATE_DIR));
        if (chooser.showOpenDialog(MainFrame.getInstance()) != JFileChooser.APPROVE_OPTION)
            return;

        File file = chooser.getSelectedFile();

        try {
            Json json = new Json();
            Project template = json.loadProject(file);

            if (template == null) {
                ApplicationFramework.getInstance()
                        .getMessageGenerator()
                        .generisiPoruku("Neispravan šablon.",
                                TipPoruke.GRESKA);
                return;
            }

            // ⬇ KOPIRANJE SADRŽAJA
            targetProject.getChildren().clear();

            MainFrame.getInstance().removeProjectView(targetProject);

            for (GraffNode child : template.getChildren()) {
                child.setParent(targetProject);
                targetProject.addChild(child);
            };

            // refresh tree
            GraffTreeImpl tree =
                    (GraffTreeImpl) MainFrame.getInstance().getGraffTree();
            tree.expandAndRefresh();

            MainFrame.getInstance().setCurrProject(targetProject);
            MainFrame.getInstance().refreshProjectTabs(targetProject);

            ApplicationFramework.getInstance()
                    .getMessageGenerator()
                    .generisiPoruku("Šablon uspešno učitan.",
                            TipPoruke.OBAVESTENJE);

        } catch (Exception ex) {
            ex.printStackTrace();
            ApplicationFramework.getInstance()
                    .getMessageGenerator()
                    .generisiPoruku("Greška pri učitavanju šablona.",
                            TipPoruke.GRESKA);
        }
    }
}
