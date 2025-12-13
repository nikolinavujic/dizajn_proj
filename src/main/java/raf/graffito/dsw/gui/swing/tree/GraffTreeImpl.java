package raf.graffito.dsw.gui.swing.tree;

import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.tree.controller.GraffTreeCellEditor;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.tree.view.GraffTreeView;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.gui.swing.message.TipErrora;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.model.decorator.*;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.model.structures.Workspace;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.view.PresentationView;
import raf.graffito.dsw.view.ProjectView;
import raf.graffito.dsw.view.SlideView;

import javax.swing.*;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

public class GraffTreeImpl implements GraffTree {

    private DefaultTreeModel treeModel;
    private GraffTreeView graffTreeView;

    private final Map<ElementItem, GraffTreeItem> elementToTreeItem = new HashMap<>();

    public GraffTreeImpl() {
        Workspace workspace = ApplicationFramework.getInstance()
                .getGraffRepository()
                .getWorkspace();

        GraffTreeItem root = new GraffTreeItem(workspace);
        this.treeModel = new DefaultTreeModel(root);
    }

    // ------------------------------------------------------------------------
    // Create Child
    // ------------------------------------------------------------------------
    public GraffNode createChild(GraffNode parent, String tip) {
        if (tip.equalsIgnoreCase("Project")) {
            return ApplicationFramework.getInstance().getGraffRepository()
                    .getProjectGraffFactory().createNode(parent);
        } else if (tip.equalsIgnoreCase("Presentation")) {
            return ApplicationFramework.getInstance().getGraffRepository()
                    .getPresentationGraffFactory().createNode(parent);
        } else if (tip.equalsIgnoreCase("Slide")) {
            return ApplicationFramework.getInstance().getGraffRepository()
                    .getSlideGraffFactory().createNode(parent);
        }
        return null;
    }

    // ------------------------------------------------------------------------
    // Refresh
    // ------------------------------------------------------------------------
    public void expandAndRefresh() {
        graffTreeView.expandPath(graffTreeView.getSelectionPath());
        SwingUtilities.updateComponentTreeUI(graffTreeView);
    }

    @Override
    public GraffTreeView getGraffTreeView() {
        return graffTreeView;
    }

    // ------------------------------------------------------------------------
    // Generate Tree
    // ------------------------------------------------------------------------
    @Override
    public GraffTreeView generateTree(Workspace workspace) {

        GraffTreeItem root = new GraffTreeItem(workspace);
        treeModel = new DefaultTreeModel(root);

        graffTreeView = new GraffTreeView(treeModel);
        graffTreeView.setEditable(true);
        graffTreeView.setCellEditor(
                new GraffTreeCellEditor(graffTreeView, new DefaultTreeCellRenderer())
        );

        graffTreeView.setDragEnabled(true);
        graffTreeView.setDropMode(DropMode.INSERT);
        graffTreeView.setTransferHandler(new GraffTreeTransferHandler());
        graffTreeView.setToggleClickCount(0);

        // DOUBLE CLICK HANDLER
        graffTreeView.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {

                    Object node = graffTreeView.getLastSelectedPathComponent();
                    if (!(node instanceof GraffTreeItem item)) return;

                    GraffNode gn = item.getGraffNode();
                    MainFrame frame = MainFrame.getInstance();

                    // ---------------------------
                    // Double click on Project
                    // ---------------------------
                    if (gn instanceof Project proj) {
                        if (frame.getCurrProject() != proj) {   // ako nije trenutno selektovan
                            frame.setCurrProject(proj);
                            frame.getTabbedPane().removeAll();  // briše stare tabove

                            // Otvori ProjectView
                            frame.getOrCreateProjectView(proj);

                            // Dodaj Presentation tabove i Slide tabove
                            for (GraffNode child : proj.getChildren()) {
                                if (child instanceof Presentation pres) {
                                    frame.addPresentationTabs(pres);
                                } else if (child instanceof Slide sl) {
                                    frame.addSlideTabs(sl);
                                }
                            }

                            // Prikazi prvi slajd (ako postoji)
                            for (GraffNode child : proj.getChildren()) {
                                if (child instanceof Slide sl) {
                                    frame.showSlide(sl);
                                    break;
                                } else if (child instanceof Presentation pres) {
                                    if (!pres.getChildren().isEmpty()) {
                                        frame.showSlide((Slide) pres.getChildren().get(0));
                                        break;
                                    }
                                }
                            }

                            // Ažuriraj boju tabova
                            frame.updateProjectTabsColor(proj);
                        }
                    }
                    else if (gn instanceof Slide sl) {

                        GraffNode parent = sl.getParent();
                        Project proj;

                        if (parent instanceof Presentation pres) {
                            proj = (Project) pres.getParent();
                        } else {
                            proj = (Project) parent;
                        }

                        if (frame.getCurrProject() != proj) {
                            frame.setCurrProject(proj);
                            frame.getTabbedPane().removeAll();
                            frame.getOrCreateProjectView(proj);

                            for (GraffNode child : proj.getChildren()) {
                                if (child instanceof Presentation p) {
                                    frame.addPresentationTabs(p);
                                } else if (child instanceof Slide s) {
                                    frame.addSlideTabs(s);
                                }
                            }
                        }

                        if (parent instanceof Presentation) {
                            frame.showSlide(sl);
                        }
                    }

                }
            }
        });

        return graffTreeView;
    }

    // ------------------------------------------------------------------------
    // Add Element Node
    // ------------------------------------------------------------------------
    public void addElementNode(Slide slide, ElementItem element) {
        if (slide == null || element == null || graffTreeView == null) return;
        if (elementToTreeItem.containsKey(element)) return;

        SwingUtilities.invokeLater(() -> {
            DefaultTreeModel model = (DefaultTreeModel) graffTreeView.getModel();
            GraffTreeItem root = (GraffTreeItem) model.getRoot();
            GraffTreeItem slideItem = findTreeItemForNode(root, slide);
            if (slideItem == null) return;

            GraffTreeItem elementItem = new GraffTreeItem(element);
            model.insertNodeInto(elementItem, slideItem, slideItem.getChildCount());

            elementToTreeItem.put(element, elementItem);
            graffTreeView.scrollPathToVisible(new TreePath(elementItem.getPath()));
        });
    }

    // ------------------------------------------------------------------------
    // Remove Element Node
    // ------------------------------------------------------------------------
    public void removeElementNode(ElementItem element) {
        if (element == null || graffTreeView == null) return;

        SwingUtilities.invokeLater(() -> {
            GraffTreeItem node = elementToTreeItem.remove(element);
            if (node != null) {
                try {
                    ((DefaultTreeModel) graffTreeView.getModel())
                            .removeNodeFromParent(node);
                } catch (Exception ignored) {}
                SwingUtilities.updateComponentTreeUI(graffTreeView);
            }
        });
    }

    // ------------------------------------------------------------------------
    // Find Tree Item
    // ------------------------------------------------------------------------
    private GraffTreeItem findTreeItemForNode(GraffTreeItem root, GraffNode target) {
        if (root == null || target == null) return null;

        if (root.getGraffNode() == target) return root;

        for (int i = 0; i < root.getChildCount(); i++) {
            Object childObj = root.getChildAt(i);
            if (childObj instanceof GraffTreeItem child) {
                GraffTreeItem found = findTreeItemForNode(child, target);
                if (found != null) return found;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------
    // Add Child Node (Project / Presentation / Slide)
    // ------------------------------------------------------------------------
    public void addChild(GraffTreeItem parent) {
        GraffNode node = parent.getGraffNode();

        if (node instanceof Slide) {
            ApplicationFramework.getInstance().getMessageGenerator()
                    .generisiPoruku(TipErrora.SLIDE_CANT_HAVE_SLIDE.toString(), TipPoruke.GRESKA);
            return;
        }

        if (node instanceof Presentation pres) {
            Slide slide = (Slide) createChild(node, "Slide");
            pres.addChild(slide);
            parent.add(new GraffTreeItem(slide));
            expandAndRefresh();
            return;
        }

        // Dialog for choosing child type
        JDialog izbor = new JDialog(MainFrame.getInstance(), "Podcvor projekta", true);
        izbor.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));
        izbor.setSize(300, 100);
        izbor.setLocationRelativeTo(MainFrame.getInstance());

        JButton btnPrezentacija = new JButton("Presentation");
        JButton btnSlajd = new JButton("Slide");

        btnPrezentacija.addActionListener(e -> {
            if (node instanceof Workspace ws) {
                openColorDialog(ws, parent, "Presentation");
            } else if (node instanceof Project pr) {
                Presentation pres = (Presentation) createChild(node, "Presentation");
                pr.addChild(pres);
                parent.add(new GraffTreeItem(pres));
            }
            expandAndRefresh();
            izbor.dispose();
        });

        btnSlajd.addActionListener(e -> {
            if (node instanceof Workspace ws) {
                openColorDialog(ws, parent, "Slide");
            } else if (node instanceof Project pr) {
                Slide slide = (Slide) createChild(node, "Slide");
                pr.addChild(slide);
                parent.add(new GraffTreeItem(slide));
            }
            expandAndRefresh();
            izbor.dispose();
        });

        izbor.add(btnPrezentacija);
        izbor.add(btnSlajd);
        izbor.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        izbor.setVisible(true);

        expandAllNodes(graffTreeView);
    }

    // ------------------------------------------------------------------------
    // Delete Child
    // ------------------------------------------------------------------------
    @Override
    public void deleteChild(GraffTreeItem selectedChild) {
        if (selectedChild == null || graffTreeView == null) return;

        GraffNode node = selectedChild.getGraffNode();
        MainFrame frame = MainFrame.getInstance();

        if (node instanceof Workspace) {
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.NODE_CANNOT_BE_DELETED.toString(), TipPoruke.GRESKA);
            return;
        }

        // PROJECT DELETE
        if (node instanceof Project proj) {
            for (GraffNode child : proj.getChildren()) {
                if (child instanceof Presentation pres) {
                    int idx = frame.getTabbedPane().indexOfTab(pres.getNaziv());
                    if (idx != -1) frame.getTabbedPane().remove(idx);
                }
                if (child instanceof Slide sl) {
                    removeSlideTab(frame, sl);
                }
            }

            frame.removeProjectView(proj);

            // obriši iz workspace modela
            if (proj.getParent() instanceof Workspace ws)
                ws.removeChild(proj);
        }

        // PRESENTATION DELETE
        else if (node instanceof Presentation pres) {

            // zatvori presentation tab
            for (int i = frame.getTabbedPane().getTabCount() - 1; i >= 0; i--) {
                Component comp = frame.getTabbedPane().getComponentAt(i);
                if (comp instanceof PresentationView pv && pv.getPresentation() == pres) {
                    frame.getTabbedPane().remove(i);
                }
            }

            // izbaci iz projekta
            if (pres.getParent() instanceof Project pr)
                pr.removeChild(pres);
        }

        // SLIDE DELETE
        else if (node instanceof Slide slide) {

            // ako je dete prezentacije
            if (slide.getParent() instanceof Presentation pres) {
                pres.removeChild(slide);
            }
            // ako je direktno u projektu !!!
            else if (slide.getParent() instanceof Project proj) {
                proj.removeChild(slide);
            }
            removeSlideTab(frame, slide);
        }

        // ukloni iz stabla
        try {
            ((DefaultTreeModel) graffTreeView.getModel()).removeNodeFromParent(selectedChild);
        } catch (Exception ignored) {}


        SwingUtilities.updateComponentTreeUI(graffTreeView);

        // PROVERI da li je projekat ostao prazan → ako jeste obriši ga
        GraffNode parent = node.getParent();
        if (parent instanceof Project proj) {
            if (proj.getChildren().isEmpty() && proj.getParent() instanceof Workspace ws) {
                frame.removeProjectView(proj);

                ws.removeChild(proj);

                GraffTreeItem root = (GraffTreeItem) ((DefaultTreeModel) graffTreeView.getModel()).getRoot();
                GraffTreeItem projItem = findTreeItemForNode(root, proj);
                if (projItem != null) {
                    try {
                        ((DefaultTreeModel) graffTreeView.getModel()).removeNodeFromParent(projItem);
                    } catch (Exception ignored) {}
                }

                // zatvori sve tabove vezane za taj projekat
                for (int i = frame.getTabbedPane().getTabCount() - 1; i >= 0; i--) {
                    Component comp = frame.getTabbedPane().getSelectedComponent();
                    if (comp instanceof PresentationView pv && pv.getPresentation().getParent() == proj) {
                        frame.getTabbedPane().remove(i);
                    }
                    if (comp instanceof SlideView sv && sv.getSlide().getParent() == proj) {
                        frame.getTabbedPane().remove(i);
                    }
                }
            }
        }
    }

    public static void expandAllNodes(JTree tree) {
        int i = 0;
        while (i < tree.getRowCount()) {
            tree.expandRow(i++);
        }
    }

    private void removeSlideTab(MainFrame frame, Slide slide) {
        for (int i = frame.getTabbedPane().getTabCount() - 1; i >= 0; i--) {
            Component comp = frame.getTabbedPane().getComponentAt(i);
            if (comp instanceof SlideView sv && sv.getSlide() == slide) {
                frame.getTabbedPane().remove(i);
            }
        }
    }

    // ------------------------------------------------------------------------
    // Open Color Dialog
    // ------------------------------------------------------------------------
    public void openColorDialog(Workspace ws, GraffTreeItem parent, String type) {

        JDialog color = new JDialog(MainFrame.getInstance(), "Odaberi boju", true);
        color.setLayout(new BorderLayout());
        color.setSize(350, 150);
        color.setLocationRelativeTo(MainFrame.getInstance());

        JLabel lblBoja = new JLabel("Boja (RGB):");

        JPanel rgbPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        JTextField txtR = new JTextField(4);
        JTextField txtG = new JTextField(4);
        JTextField txtB = new JTextField(4);

        rgbPanel.add(new JLabel("R"));
        rgbPanel.add(txtR);
        rgbPanel.add(new JLabel("G"));
        rgbPanel.add(txtG);
        rgbPanel.add(new JLabel("B"));
        rgbPanel.add(txtB);

        JButton btnOk = new JButton("OK");

        btnOk.addActionListener(e1 -> {
            try {
                int r = Integer.parseInt(txtR.getText().trim());
                int g = Integer.parseInt(txtG.getText().trim());
                int b = Integer.parseInt(txtB.getText().trim());

                if (r < 0 || r > 255 || g < 0 || g > 255 || b < 0 || b > 255) {
                    ApplicationFramework.getInstance().getMessageGenerator()
                            .generisiPoruku("RGB mora biti u opsegu 0-255.", TipPoruke.GRESKA);
                    return;
                }

                Color selectedColor = new Color(r, g, b);

                Project project = (Project) createChild(ws, "Project");
                ws.addChild(project);

                GraffColor base = new SimpleColor(0, 0, 0);
                base = new ColorR(base, r);
                base = new ColorG(base, g);
                base = new ColorB(base, b);

                project.setGraffColor(base);

                boolean colorUsed = false;
                for (GraffNode child : ws.getChildren()) {
                    if (child instanceof Project existingProj && existingProj != project) {
                        if (existingProj.getAWTColor().equals(selectedColor)) {
                            colorUsed = true;
                            break;
                        }
                    }
                }

                if (colorUsed) {
                    ApplicationFramework.getInstance().getMessageGenerator()
                            .generisiPoruku(TipErrora.COLOR_ALREADY_USED.toString(), TipPoruke.GRESKA);
                    return;
                }

                if (type.equals("Presentation")) {
                    Presentation pres = (Presentation) createChild(project, "Presentation");
                    project.addChild(pres);

                    GraffTreeItem projectItem = new GraffTreeItem(project);
                    projectItem.add(new GraffTreeItem(pres));
                    parent.add(projectItem);

                } else if (type.equals("Slide")) {
                    Slide slide = (Slide) createChild(project, "Slide");
                    project.addChild(slide);

                    GraffTreeItem projectItem = new GraffTreeItem(project);
                    projectItem.add(new GraffTreeItem(slide));
                    parent.add(projectItem);
                }
                color.dispose();

            } catch (NumberFormatException e) {
                ApplicationFramework.getInstance().getMessageGenerator()
                        .generisiPoruku("Unesite validne vrednosti za RGB.", TipPoruke.GRESKA);
            }
        });

        JPanel panelBtn = new JPanel(new FlowLayout());
        panelBtn.add(btnOk);

        color.add(lblBoja, BorderLayout.NORTH);
        color.add(rgbPanel, BorderLayout.CENTER);
        color.add(panelBtn, BorderLayout.SOUTH);

        color.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        color.setVisible(true);
    }

    // ------------------------------------------------------------------------
    @Override
    public GraffTreeItem getSelectedNode() {
        return (GraffTreeItem) graffTreeView.getLastSelectedPathComponent();
    }
}
