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
        if (graffTreeView == null) return;

        TreePath selectedPath = graffTreeView.getSelectionPath();

        DefaultTreeModel model =
                (DefaultTreeModel) graffTreeView.getModel();

        model.reload();

        expandAllNodes(graffTreeView);

        if (selectedPath != null) {
            graffTreeView.setSelectionPath(selectedPath);
            graffTreeView.scrollPathToVisible(selectedPath);
        }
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
                        if (frame.getCurrProject() != proj) {
                            frame.setCurrProject(proj);
                            frame.refreshProjectTabs(proj);

                            // opcionalno: prikaži prvi slajd
                            for (GraffNode child : proj.getChildren()) {
                                if (child instanceof Slide sl) {
                                    frame.showSlide(sl);
                                    frame.getImagePreviewPanel().setSlide(sl);
                                    break;
                                }
                            }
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
                            frame.refreshProjectTabs(proj);
                        }
                        frame.showSlide(sl);
                        frame.getImagePreviewPanel().setSlide(sl);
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

        SwingUtilities.invokeLater(() -> {
            DefaultTreeModel model = (DefaultTreeModel) graffTreeView.getModel();
            GraffTreeItem root = (GraffTreeItem) model.getRoot();

            // Pronađi ili kreiraj Slide node
            GraffTreeItem slideItem = findOrCreateSlideTreeItemForModel(root, slide, model);
            if (slideItem == null) return;

            // Proveri da li element već postoji
            if (elementToTreeItem.containsKey(element)) return;

            // Kreiraj i dodaj element node
            GraffTreeItem elementItem = new GraffTreeItem(element);
            model.insertNodeInto(elementItem, slideItem, slideItem.getChildCount());
            elementToTreeItem.put(element, elementItem);

            graffTreeView.scrollPathToVisible(new TreePath(elementItem.getPath()));
        });
    }

    private GraffTreeItem findOrCreateSlideTreeItemForModel(GraffTreeItem root, Slide slide, DefaultTreeModel model) {
        GraffTreeItem slideItem = findTreeItemForNode(root, slide);
        if (slideItem != null) return slideItem;

        GraffNode parentNode = slide.getParent();
        GraffTreeItem parentItem = findTreeItemForNode(root, parentNode);

        if (parentItem == null) {
            if (parentNode instanceof Project proj) {
                parentItem = new GraffTreeItem(proj);
                model.insertNodeInto(parentItem, root, root.getChildCount());
            } else if (parentNode instanceof Presentation pres) {
                Project proj = (Project) pres.getParent();
                GraffTreeItem projItem = findTreeItemForNode(root, proj);
                if (projItem == null) {
                    projItem = new GraffTreeItem(proj);
                    model.insertNodeInto(projItem, root, root.getChildCount());
                }
                parentItem = new GraffTreeItem(pres);
                model.insertNodeInto(parentItem, projItem, projItem.getChildCount());
            }
        }

        slideItem = new GraffTreeItem(slide);
        model.insertNodeInto(slideItem, parentItem, parentItem.getChildCount());

        return slideItem;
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
                    ((DefaultTreeModel) graffTreeView.getModel()).removeNodeFromParent(node);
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
        MainFrame frame = MainFrame.getInstance();

        if (node instanceof Slide) {
            ApplicationFramework.getInstance().getMessageGenerator()
                    .generisiPoruku(TipErrora.SLIDE_CANT_HAVE_SLIDE.toString(), TipPoruke.GRESKA);
            return;
        }

        if (node instanceof Presentation pres) {
            Slide slide = (Slide) createChild(node, "Slide");
            pres.addChild(slide);
            parent.add(new GraffTreeItem(slide));

            Project proj = (Project) pres.getParent();
            if (frame.getCurrProject() == proj) {
                frame.addSlideTabs(slide);
                frame.showSlide(slide);
            }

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
                if (frame.getCurrProject() == pr) {
                    frame.refreshProjectTabs(pr);
                    frame.updateDpPanel(pres);
                }

                SwingUtilities.invokeLater(() -> {
                    frame.updateDpPanel(pres);
                    frame.repaint();
                });
            }
            expandAndRefresh();
            MainFrame.getInstance().refreshDpPanel();
            izbor.dispose();
        });

        btnSlajd.addActionListener(e -> {
            if (node instanceof Workspace ws) {
                openColorDialog(ws, parent, "Slide");
            } else if (node instanceof Project pr) {
                Slide slide = (Slide) createChild(node, "Slide");
                pr.addChild(slide);
                parent.add(new GraffTreeItem(slide));


                if (frame.getCurrProject() == pr) {
                    frame.addSlideTabs(slide);
                    frame.showSlide(slide);
                    frame.getImagePreviewPanel().setSlide(slide);

                    frame.updateDpPanel(slide);
                }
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
// ADD PROJECT FROM LOAD
// ------------------------------------------------------------------------
    public void addLoadedProject(Project project) {
        if (project == null || graffTreeView == null) return;

        SwingUtilities.invokeLater(() -> {
            DefaultTreeModel model = (DefaultTreeModel) graffTreeView.getModel();
            GraffTreeItem root = (GraffTreeItem) model.getRoot();

            // Pronađi ili kreiraj tree item za ovaj projekat
            GraffTreeItem projectItem = findTreeItemForNode(root, project);

            if (projectItem == null) {
                // Ako projekat ne postoji u drvetu, dodaj ga
                projectItem = new GraffTreeItem(project);
                model.insertNodeInto(projectItem, root, root.getChildCount());
            } else {
                // Ako postoji, obriši sve njegove dece
                projectItem.removeAllChildren();
            }

            // Dodaj sve čvorove iz projekta u drvo
            addProjectChildrenToTree(project, projectItem, model);

            model.reload();
            expandAndRefresh();

            registerAllElements(project);
        });
    }

    private void registerAllElements(Project project) {
        for (GraffNode child : project.getChildren()) {
            if (child instanceof Presentation pres) {
                for (GraffNode slideNode : pres.getChildren()) {
                    if (slideNode instanceof Slide slide) {
                        for (ElementItem el : slide.getElements()) {
                            // Pronađi slide item u drvetu
                            GraffTreeItem slideItem = findTreeItemForNode((GraffTreeItem) graffTreeView.getModel().getRoot(), slide);
                            if (slideItem != null) {
                                // Pronađi element item
                                for (int i = 0; i < slideItem.getChildCount(); i++) {
                                    Object childObj = slideItem.getChildAt(i);
                                    if (childObj instanceof GraffTreeItem treeItem && treeItem.getGraffNode() == el) {
                                        elementToTreeItem.put(el, treeItem);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (child instanceof Slide slide) {
                for (ElementItem el : slide.getElements()) {
                    // Pronađi slide item u drvetu
                    GraffTreeItem slideItem = findTreeItemForNode((GraffTreeItem) graffTreeView.getModel().getRoot(), slide);
                    if (slideItem != null) {
                        // Pronađi element item
                        for (int i = 0; i < slideItem.getChildCount(); i++) {
                            Object childObj = slideItem.getChildAt(i);
                            if (childObj instanceof GraffTreeItem treeItem && treeItem.getGraffNode() == el) {
                                elementToTreeItem.put(el, treeItem);
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    private void addProjectChildrenToTree(Project project, GraffTreeItem projectItem, DefaultTreeModel model) {
        for (GraffNode child : project.getChildren()) {
            if (child instanceof Presentation pres) {
                GraffTreeItem presItem = new GraffTreeItem(pres);
                model.insertNodeInto(presItem, projectItem, projectItem.getChildCount());

                // Dodaj slide-ove prezentacije
                for (GraffNode slideNode : pres.getChildren()) {
                    if (slideNode instanceof Slide slide) {
                        GraffTreeItem slideItem = new GraffTreeItem(slide);
                        model.insertNodeInto(slideItem, presItem, presItem.getChildCount());

                        // 🔥 BITNO: Dodaj i elemente u drvo!
                        addElementsToTree(slide, slideItem, model);
                    }
                }

            } else if (child instanceof Slide slide) {
                // Ako su slide-ovi direktno u projektu
                GraffTreeItem slideItem = new GraffTreeItem(slide);
                model.insertNodeInto(slideItem, projectItem, projectItem.getChildCount());

                // 🔥 BITNO: Dodaj i elemente u drvo!
                addElementsToTree(slide, slideItem, model);
            }
        }
    }

    private void addElementsToTree(Slide slide, GraffTreeItem slideItem, DefaultTreeModel model) {
        if (slide.getElements() == null) return;

        for (ElementItem el : slide.getElements()) {
            GraffTreeItem elItem = new GraffTreeItem(el);
            model.insertNodeInto(elItem, slideItem, slideItem.getChildCount());

            // Mapiraj element na tree item (za kasnije brisanje/selekciju)
            elementToTreeItem.put(el, elItem);
        }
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

            Workspace ws = ApplicationFramework.getInstance()
                    .getGraffRepository()
                    .getWorkspace();

            ws.removeChild(proj);

            proj.setParent(null);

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
                removeSlideTab(frame, slide);
            }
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

                // -------------------------
                // KREIRANJE PROJECT-A
                // -------------------------
                Project project = (Project) createChild(ws, "Project");
                ws.addChild(project);

                GraffColor base = new SimpleColor(0, 0, 0);
                base = new ColorR(base, r);
                base = new ColorG(base, g);
                base = new ColorB(base, b);
                project.setGraffColor(base);

                // provera boje
                for (GraffNode child : ws.getChildren()) {
                    if (child instanceof Project p && p != project) {
                        if (p.getAWTColor().equals(selectedColor)) {
                            ApplicationFramework.getInstance().getMessageGenerator()
                                    .generisiPoruku(TipErrora.COLOR_ALREADY_USED.toString(), TipPoruke.GRESKA);
                            return;
                        }
                    }
                }

                // -------------------------
                // DODAVANJE DECE
                // -------------------------
                GraffTreeItem projectItem = new GraffTreeItem(project);

                if (type.equals("Presentation")) {
                    Presentation pres = (Presentation) createChild(project, "Presentation");
                    project.addChild(pres);
                    projectItem.add(new GraffTreeItem(pres));

                } else if (type.equals("Slide")) {
                    Slide slide = (Slide) createChild(project, "Slide");
                    project.addChild(slide);
                    projectItem.add(new GraffTreeItem(slide));
                }

                // -------------------------
                // SAMO DRVO
                // -------------------------
                parent.add(projectItem);
                expandAndRefresh();

                color.dispose();

            } catch (NumberFormatException ex) {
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