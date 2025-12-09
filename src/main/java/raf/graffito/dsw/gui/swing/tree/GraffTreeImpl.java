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

    public GraffTreeImpl() {
        Workspace workspace = ApplicationFramework.getInstance().getGraffRepository().getWorkspace();
        GraffTreeItem root = new GraffTreeItem(workspace);
        this.treeModel = new DefaultTreeModel(root);
    }

    public GraffNode createChild(GraffNode parent, String tip) {
        if (tip.equalsIgnoreCase("Project")) {
            return ApplicationFramework.getInstance().getGraffRepository().getProjectGraffFactory().createNode(parent);
        } else if (tip.equalsIgnoreCase("Presentation")) {
            return ApplicationFramework.getInstance().getGraffRepository().getPresentationGraffFactory().createNode(parent);
        } else if (tip.equalsIgnoreCase("Slide")) {
            return ApplicationFramework.getInstance().getGraffRepository().getSlideGraffFactory().createNode(parent);
        }
        return null;
    }

    public void expandAndRefresh() {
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

        graffTreeView.setDragEnabled(true);
        graffTreeView.setDropMode(DropMode.INSERT);
        graffTreeView.setTransferHandler(new GraffTreeTransferHandler());

        graffTreeView.setToggleClickCount(0);

        graffTreeView.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    Object node = graffTreeView.getLastSelectedPathComponent();
                    if (node instanceof GraffTreeItem item) {
                        GraffNode gn = item.getGraffNode();
                        MainFrame frame = MainFrame.getInstance();
                        if (gn instanceof Project proj) {
                            frame.getTabbedPane().removeAll();
                            ProjectView projView = new ProjectView(proj);
                            proj.addSubscriber(projView);
                            for (GraffNode child : proj.getChildren()) {
                                if (child instanceof Presentation pres) {
                                    frame.addPresentationTabs(pres);
                                }
                            }
                            if (!proj.getChildren().isEmpty()) {
                                for (GraffNode child : proj.getChildren()) {
                                    if (child instanceof Presentation firstPres) {
                                        frame.addPresentationTabs(firstPres);
                                        break;
                                    }
                                }
                            }
                        }
                        if (gn instanceof Slide sl) {
                            MainFrame frame1 = MainFrame.getInstance();
                            JTabbedPane tabs = frame1.getTabbedPane();
                            Presentation parentPres = (Presentation) sl.getParent();
                            Project parentProj = (Project) parentPres.getParent();
                            Project curr = frame.getCurrProject();
                            if (curr != parentProj) {
                                tabs.removeAll();
                                ProjectView projView = new ProjectView(parentProj);
                                parentProj.addSubscriber(projView);
                                for (GraffNode child : parentProj.getChildren()) {
                                    if (child instanceof Presentation p) {
                                        frame.addPresentationTabs(p);
                                    }
                                }
                                frame.setCurrProject(parentProj);
                            }

                            for (int i = 0; i < tabs.getTabCount(); i++) {
                                Component c = tabs.getComponentAt(i);
                                if (c instanceof PresentationView pv && pv.getPresentation() == parentPres) {
                                    tabs.setSelectedIndex(i);
                                    pv.showSlide(sl);
                                    break;
                                }
                            }
                        }

                    }
                }
            }
        });
        return graffTreeView;
    }

    public void addChildToTree(GraffTreeItem parentItem, GraffNode childNode) {
        GraffTreeItem childItem = new GraffTreeItem(childNode);
        treeModel.insertNodeInto(childItem, parentItem, parentItem.getChildCount());
        graffTreeView.scrollPathToVisible(new TreePath(childItem.getPath()));
    }

    public void deleteChildFromTree(GraffTreeItem childItem) {
        treeModel.removeNodeFromParent(childItem);
        SwingUtilities.updateComponentTreeUI(graffTreeView);
    }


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
            expandAndRefresh();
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
                openColorDialog(ws, parent, "Presentation");
            } else if (node instanceof Project pr) {
                Presentation presentation = (Presentation) createChild(node, "Presentation");
                pr.addChild(presentation);
                parent.add(new GraffTreeItem(presentation));

                MainFrame frame = MainFrame.getInstance();
                Presentation currPres = frame.getCurrPresentation();
                if (currPres != null && currPres.getParent() == pr) {
                    frame.addPresentationTabs(presentation);
                }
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

    public void addElementToSlide(Slide slide, ElementItem element) {
        slide.addElement(element);
    }

    public void deleteElementFromSlide(Slide slide, ElementItem element) {
        slide.removeElement(element);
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

                MainFrame frame = MainFrame.getInstance();
                int index = frame.getTabbedPane().indexOfTab(pres.getNaziv());
                if (index != -1) {
                    frame.getTabbedPane().remove(index);
                }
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

    public void openColorDialog(Workspace ws, GraffTreeItem parent, String type) {
        JDialog color = new JDialog(MainFrame.getInstance(), "Odaberi boju", true);
        color.setLayout(new BorderLayout());
        color.setSize(350, 150);
        color.setLocationRelativeTo(MainFrame.getInstance());

        JLabel lblBoja = new JLabel("Boja (RGB):");
        JPanel bojaRGBPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bojaRGBPanel.add(lblBoja);
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel rgbPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        JTextField txtR = new JTextField(4);
        JTextField txtG = new JTextField(4);
        JTextField txtB = new JTextField(4);
        JLabel lblR = new JLabel("R");
        JLabel lblG = new JLabel("G");
        JLabel lblB = new JLabel("B");
        rgbPanel.add(lblR);
        rgbPanel.add(txtR);
        rgbPanel.add(lblG);
        rgbPanel.add(txtG);
        rgbPanel.add(lblB);
        rgbPanel.add(txtB);
        JButton btnOk = new JButton("OK");
        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBtn.add(btnOk);

        btnOk.addActionListener(e1 -> {
            try {
                int r = Integer.parseInt(txtR.getText().trim());
                int g = Integer.parseInt(txtG.getText().trim());
                int b = Integer.parseInt(txtB.getText().trim());
                if (r < 0 || r > 255 || g < 0 || g > 255 || b < 0 || b > 255) {
                    ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("RGB mora biti u opsegu 0-255.", TipPoruke.GRESKA);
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
                    ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.COLOR_ALREADY_USED.toString(), TipPoruke.GRESKA);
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
                MainFrame.getInstance().updateProjectTabsColor(project);
                color.dispose();
            } catch (NumberFormatException e) {
                ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Unesite validne vrednosti za RGB.", TipPoruke.GRESKA);
            }
        });

        color.add(bojaRGBPanel, BorderLayout.NORTH);
        color.add(rgbPanel, BorderLayout.CENTER);
        color.add(panelBtn, BorderLayout.SOUTH);
        color.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        color.setVisible(true);
    }

    @Override
    public GraffTreeItem getSelectedNode() {
        return (GraffTreeItem) graffTreeView.getLastSelectedPathComponent();
    }
}
