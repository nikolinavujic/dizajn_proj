package raf.graffito.dsw.gui.swing.tree;

import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.tree.controller.GraffTreeCellEditor;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.tree.view.GraffTreeView;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.gui.swing.message.TipErrora;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.model.factory.GraffNodeFactory;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.model.structures.Workspace;
import raf.graffito.dsw.view.PresentationView;
import raf.graffito.dsw.view.ProjectView;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GraffTreeImpl implements GraffTree {
    private DefaultTreeModel treeModel;
    private GraffTreeView graffTreeView;
    private GraffNodeFactory nodeFactory;

    public GraffTreeImpl() {
        Workspace workspace = ApplicationFramework.getInstance().getGraffRepository().getWorkspace();
        GraffTreeItem root = new GraffTreeItem(workspace);
        this.treeModel = new DefaultTreeModel(root);
        this.nodeFactory = ApplicationFramework.getInstance().getGraffRepository().getNodeFactory();
    }

    public GraffNode createChild(GraffNode parent, String tip) {
        return nodeFactory.createNode(parent, tip);
    }

    public void expandAndRefresh(GraffTreeItem item) {
        graffTreeView.expandPath(graffTreeView.getSelectionPath());
        SwingUtilities.updateComponentTreeUI(graffTreeView);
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

        graffTreeView.setToggleClickCount(0);

        graffTreeView.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    TreePath path = graffTreeView.getPathForLocation(e.getX(), e.getY());
                    if (path == null) return;

                    Object nodeObj = ((GraffTreeItem) path.getLastPathComponent()).getUserObject();
                    MainFrame frame = MainFrame.getInstance();

                    if (nodeObj instanceof Presentation pres) {
                        // Otvori tab ako nije otvoren
                        frame.addPresentationTabs(pres);

                        // Update desnog panela sa nazivom prezentacije
                        JPanel dp = frame.getDp();
                        dp.removeAll();
                        dp.add(new JLabel("Prezentacija: " + pres.getNaziv()));
                        dp.revalidate();
                        dp.repaint();

                    } else if (nodeObj instanceof Project proj) {
                        // Samo update desnog panela sa informacijama o projektu
                        JPanel dp = frame.getDp();
                        dp.removeAll();
                        JPanel infoPanel = new JPanel(new GridLayout(2,1));
                        infoPanel.add(new JLabel("Projekt: " + proj.getTitle()));
                        infoPanel.add(new JLabel("Autor: " + proj.getAuthor()));
                        dp.add(infoPanel);
                        dp.revalidate();
                        dp.repaint();
                    }
                }
            }
        });
        return graffTreeView;
    }

    @Override
    public void addChild(GraffTreeItem parent) {
        GraffNode node = parent.getGraffNode();

        if (node instanceof Slide) {
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.SLIDE_CANT_HAVE_SLIDE.toString(), TipPoruke.GRESKA);
            return;
        }

        if (node instanceof Presentation pres) {
            Slide slide = (Slide) createChild(node, "Slide");
            pres.addChild(slide);
            parent.add(new GraffTreeItem(slide));
            expandAndRefresh(parent);
            return;
        }

        JDialog izbor = new JDialog(MainFrame.getInstance(), "Podcvor projekta", true);
        izbor.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));
        izbor.setSize(300, 100);
        izbor.setLocationRelativeTo(MainFrame.getInstance());

        JButton btnPrezentacija = new JButton("Presentation");
        JButton btnSlajd = new JButton("Slide");

        btnPrezentacija.addActionListener(e -> {
            if (node instanceof Workspace ws) {
                Project project = (Project) createChild(ws, "Project");
                ws.addChild(project);

                Presentation presentation = (Presentation) createChild(project, "Presentation");
                project.addChild(presentation);

                GraffTreeItem projectItem = new GraffTreeItem(project);
                projectItem.add(new GraffTreeItem(presentation));
                parent.add(projectItem);
            } else if (node instanceof Project pr) {
                Presentation presentation = (Presentation) createChild(node, "Presentation");
                pr.addChild(presentation);
                parent.add(new GraffTreeItem(presentation));
            }
            expandAndRefresh(parent);
            izbor.dispose();
        });

        btnSlajd.addActionListener(e -> {
            if (node instanceof Workspace ws) {
                Project project = (Project) createChild(ws, "Project");
                ws.addChild(project);

                Slide slide = (Slide) createChild(project, "Slide");
                project.addChild(slide);

                GraffTreeItem projectItem = new GraffTreeItem(project);
                projectItem.add(new GraffTreeItem(slide));
                parent.add(projectItem);
            } else if (node instanceof Project pr) {
                Slide slide = (Slide) createChild(node, "Slide");
                pr.addChild(slide);
                parent.add(new GraffTreeItem(slide));
            }

            expandAndRefresh(parent);
            izbor.dispose();
        });

        izbor.add(btnPrezentacija);
        izbor.add(btnSlajd);
        izbor.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        izbor.setVisible(true);
        expandAllNodes(graffTreeView);
    }


    public static void expandAllNodes(JTree tree) {
        int i = 0;
        while (i < tree.getRowCount()) {
            tree.expandRow(i);
            i++;
        }
    }

    @Override
    public void deleteChild(GraffTreeItem selectedChild) {
        if (selectedChild == null) return;

        GraffNode node = selectedChild.getGraffNode();
        GraffNode parent = node.getParent();

        if (node instanceof Workspace) {
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.NODE_CANNOT_BE_DELETED.toString(), TipPoruke.GRESKA);
            return;
        }

        if (parent instanceof Project proj) {
            if (node instanceof Presentation pres) {
                proj.removeChild(pres);
            } else if (node instanceof Slide slide) {
                proj.removeChild(slide);
            }
        } else if (parent instanceof Presentation pres) {
            if (node instanceof Slide slide) {
                pres.removeChild(slide);
            }
        }

        DefaultTreeModel model = (DefaultTreeModel) graffTreeView.getModel();
        model.removeNodeFromParent(selectedChild);
        SwingUtilities.updateComponentTreeUI(graffTreeView);
    }

    @Override
    public GraffTreeItem getSelectedNode() {
        return (GraffTreeItem) graffTreeView.getLastSelectedPathComponent();
    }
}
