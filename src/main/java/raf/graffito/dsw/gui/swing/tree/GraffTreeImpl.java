package raf.graffito.dsw.gui.swing.tree;

import lombok.Getter;
import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.tree.controller.GraffTreeCellEditor;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.tree.view.GraffTreeView;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;
import raf.graffito.dsw.gui.swing.message.TipErrora;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.model.structures.Workspace;

import javax.swing.*;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;

public class GraffTreeImpl implements GraffTree{
    private DefaultTreeModel treeModel;
    private GraffTreeView graffTreeView;

    public GraffNode createChild(GraffNode parent, String tip){
        if(parent instanceof Workspace ws && tip.equals("Project")){
            Project project = new Project(ws, null, "");
            ws.addProject(project);
            return project;
        }
        else if(parent instanceof Project proj){
            //Project proj = (Project) parent;
            if(tip.equals("Presentation")){
                Presentation presentation = new Presentation(proj, null);
                proj.addPresentation(presentation);
                return presentation;
            }
            else if(tip.equals("Slide")){
                Slide slide = new Slide(proj, null);
                proj.addSlide(slide);
                return slide;
            }
        }
        else if(parent instanceof Presentation pres && tip.equals("Slide")){
            Slide slide = new Slide(pres, "Slide");
            pres.addSlide(slide);
            return slide;
        }
        return null;
    }

    @Override
    public GraffTreeView getGraffTreeView() {
        return graffTreeView;
    }

    @Override
    public GraffTreeView generateTree(Workspace workspace) {
        GraffTreeItem root = new GraffTreeItem(workspace);
        treeModel = new DefaultTreeModel(root);
        graffTreeView = new GraffTreeView(treeModel);

        graffTreeView.setEditable(true);
        graffTreeView.setCellEditor(new GraffTreeCellEditor(graffTreeView, new DefaultTreeCellRenderer()));
        graffTreeView.setInvokesStopCellEditing(true);

        return graffTreeView;
    }

    @Override
    public void addChild(GraffTreeItem parent) {
        GraffNode node = parent.getGraffNode();

        if(node instanceof Slide){
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.SLIDE_CANT_HAVE_SLIDE.toString(), TipPoruke.GRESKA);
            return;
        }

        if(node instanceof Presentation){
            Slide slide = (Slide) createChild(node, "Slide");
            ((GraffNodeComposite)node).addChild(slide);
            parent.add(new GraffTreeItem(slide));

            graffTreeView.expandPath(graffTreeView.getSelectionPath());
            SwingUtilities.updateComponentTreeUI(graffTreeView);
            return;
        }

        JDialog izbor = new JDialog(MainFrame.getInstance(), "Podcvor projekta", true);
        izbor.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));
        izbor.setSize(300, 100);
        izbor.setLocationRelativeTo(MainFrame.getInstance());

        JButton btnPrezentacija = new JButton("Presentation");
        JButton btnSlajd = new JButton("Slide");

        btnPrezentacija.addActionListener(e -> {
            if(node instanceof Workspace){
                Workspace ws = (Workspace) node;
                Project project = (Project) createChild(ws, "Project");
                ((GraffNodeComposite)ws).addChild(project);

                Presentation presentation = (Presentation) createChild(project, "Presentation");
                ((GraffNodeComposite)project).addChild(presentation);

                GraffTreeItem projectItem = new GraffTreeItem(project);
                projectItem.add(new GraffTreeItem(presentation));
                parent.add(projectItem);
            }
            else if(node instanceof Project) {
                Presentation presentation = (Presentation) createChild(node, "Presentation");
                ((GraffNodeComposite)node).addChild(presentation);

                parent.add(new GraffTreeItem(presentation));
            }

            graffTreeView.expandPath(graffTreeView.getSelectionPath());
            SwingUtilities.updateComponentTreeUI(graffTreeView);
            izbor.dispose();
        });

        btnSlajd.addActionListener(e -> {
            if(node instanceof Workspace){
                Workspace ws = (Workspace) node;
                Project project = (Project) createChild(ws, "Project");
                ((GraffNodeComposite)ws).addChild(project);

                Slide slide = (Slide) createChild(project, "Slide");
                ((GraffNodeComposite)project).addChild(slide);

                GraffTreeItem projectItem = new GraffTreeItem(project);
                projectItem.add(new GraffTreeItem(slide));
                parent.add(projectItem);
            }
            else if(node instanceof Project){
                Slide slide = (Slide) createChild(node, "Slide");
                ((GraffNodeComposite)node).addChild(slide);
                parent.add(new GraffTreeItem(slide));
            }

            graffTreeView.expandPath(graffTreeView.getSelectionPath());
            SwingUtilities.updateComponentTreeUI(graffTreeView);
            izbor.dispose();
        });

        izbor.add(btnPrezentacija);
        izbor.add(btnSlajd);
        izbor.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        izbor.setVisible(true);
    }

    @Override
    public void deleteChild(GraffTreeItem selectedChild) {
        if(selectedChild == null) return;

        GraffNode node = selectedChild.getGraffNode();
        GraffNode parent = node.getParent();

        if(node instanceof Workspace){
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.NODE_CANNOT_BE_DELETED.toString(), TipPoruke.GRESKA);
            return;
        }

        if(parent instanceof Project proj){
            if(node instanceof Presentation pres){
                proj.removePresentation(pres);
            }
            else if(node instanceof Slide slide){
                proj.removeSlide(slide);
            }
        }
        else if(parent instanceof Presentation pres){
            if(node instanceof Slide slide){
                pres.removeSlide(slide);
            }
        }

        DefaultTreeModel model = (DefaultTreeModel) graffTreeView.getModel();
        model.removeNodeFromParent(selectedChild);
        SwingUtilities.updateComponentTreeUI(graffTreeView);
    }

    @Override
    public GraffTreeItem getSelectedNode() {
        return (GraffTreeItem)graffTreeView.getLastSelectedPathComponent();
    }
}
