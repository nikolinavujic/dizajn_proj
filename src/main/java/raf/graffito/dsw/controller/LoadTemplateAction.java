package raf.graffito.dsw.controller;

import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.gui.swing.tree.GraffTreeImpl;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.prototype.ImageItem;
import raf.graffito.dsw.serializer.Json;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.File;

public class LoadTemplateAction extends AbstractGraffAction {
    private static final String TEMPLATE_DIR = "src/main/resources/templates";
    private static final String ICON_PATH = "/images/loadtemplate.png";

    public LoadTemplateAction() {
        putValue(NAME, "Load Template");
        putValue(SHORT_DESCRIPTION, "Load template into selected project");
        putValue(SMALL_ICON, loadIcon(ICON_PATH));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        GraffTreeItem selected = MainFrame.getInstance().getGraffTree().getSelectedNode();

        if (selected == null || !(selected.getGraffNode() instanceof Project targetProject)) {
            ApplicationFramework.getInstance()
                    .getMessageGenerator()
                    .generisiPoruku("Morate selektovati projekat.",
                            TipPoruke.GRESKA);
            return;
        }

        File templateDir = new File(TEMPLATE_DIR);
        if (!templateDir.exists()) templateDir.mkdirs();

        JFileChooser chooser = new JFileChooser(templateDir);
        if (chooser.showOpenDialog(MainFrame.getInstance()) != JFileChooser.APPROVE_OPTION)
            return;

        File file = chooser.getSelectedFile();

        try {
            Json json = new Json();
            Project template = json.loadProject(file);

            if (template == null) {
                ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Neispravan šablon.", TipPoruke.GRESKA);
                return;
            }

            MainFrame.getInstance().removeProjectView(targetProject);

            targetProject.getChildren().clear();

            GraffTreeImpl tree = (GraffTreeImpl) MainFrame.getInstance().getGraffTree();
            GraffTreeItem projectItem = tree.getSelectedNode();

            if (projectItem != null && projectItem.getGraffNode() == targetProject) {
                projectItem.removeAllChildren();
            }

            for (GraffNode child : template.getChildren()) {
                if (child instanceof Presentation presTemplate) {
                    Presentation newPres = new Presentation(targetProject, presTemplate.getNaziv());
                    targetProject.addChild(newPres);

                    for (GraffNode slideNode : presTemplate.getChildren()) {
                        if (slideNode instanceof Slide slideTemplate) {
                            Slide newSlide = new Slide(newPres, slideTemplate.getNaziv());
                            newPres.addChild(newSlide);

                            for (ElementItem el : slideTemplate.getElements()) {
                                ElementItem cloned = (ElementItem) el.clone();
                                cloned.setSlide(newSlide);
                                newSlide.addElement(cloned);

                                if (cloned instanceof ImageItem imgItem) {
                                    if (imgItem.getImagePath() != null) {
                                        imgItem.loadImage();
                                    }
                                }

                                if (tree != null) {
                                    tree.addElementNode(newSlide, cloned);
                                }
                            }
                        }
                    }

                } else if (child instanceof Slide slideTemplate) {
                    Slide newSlide = new Slide(targetProject, slideTemplate.getNaziv());
                    targetProject.addChild(newSlide);

                    for (ElementItem el : slideTemplate.getElements()) {
                        ElementItem cloned = (ElementItem) el.clone();
                        cloned.setSlide(newSlide);
                        newSlide.addElement(cloned);

                        if (cloned instanceof ImageItem imgItem) {
                            if (el instanceof ImageItem originalImg) {
                                imgItem.setImagePath(originalImg.getImagePath());
                            }
                            if (imgItem.getImagePath() != null) {
                                imgItem.loadImage();
                            }
                        }

                        if (tree != null) {
                            tree.addElementNode(newSlide, cloned);
                        }
                    }
                }
            }

            tree.expandAndRefresh();

            tree.addLoadedProject(targetProject);

            MainFrame.getInstance().setCurrProject(targetProject);
            MainFrame.getInstance().refreshProjectTabs(targetProject);

            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Šablon uspešno učitan.", TipPoruke.OBAVESTENJE);

        } catch (Exception ex) {
            ex.printStackTrace();
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Greška pri učitavanju šablona: " + ex.getMessage(), TipPoruke.GRESKA);
        }
    }
}
