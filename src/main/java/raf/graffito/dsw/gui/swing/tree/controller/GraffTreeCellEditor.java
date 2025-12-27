package raf.graffito.dsw.gui.swing.tree.controller;

import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.message.TipErrora;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.model.structures.Workspace;

import javax.swing.*;
import javax.swing.tree.DefaultTreeCellEditor;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.util.EventObject;

public class GraffTreeCellEditor extends DefaultTreeCellEditor implements ActionListener {
    private Object clickedOn = null;
    private JTextField edit = null;

    public GraffTreeCellEditor(JTree tree, DefaultTreeCellRenderer renderer) {
        super(tree, renderer);
    }


    public Component getTreeCellEditorComponent(JTree arg0, Object arg1, boolean arg2, boolean arg3, boolean arg4, int arg5) {
        clickedOn = arg1;
        edit = new JTextField(arg1.toString());
        edit.addActionListener(this);
        return edit;
    }

    public boolean isCellEditable(EventObject arg0) {
        if (arg0 instanceof MouseEvent mouseEvent && mouseEvent.getClickCount() == 3) {
            TreePath path = tree.getPathForLocation(mouseEvent.getX(), mouseEvent.getY());
            if (path == null) return false;

            Object node = path.getLastPathComponent();
            if (node instanceof GraffTreeItem item) {
                GraffNode graffNode = item.getGraffNode();

                if (graffNode instanceof Workspace) {
                    ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.NODE_CANNOT_BE_RENAMED.toString(), TipPoruke.GRESKA);
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    public void actionPerformed(ActionEvent e) {
        if (!(clickedOn instanceof GraffTreeItem item)) {
            return;
        }
        GraffNode node = item.getGraffNode();
        String novoIme = e.getActionCommand();
        if (novoIme.isEmpty()) {
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.NAME_CANNOT_BE_EMPTY.toString(), TipPoruke.GRESKA);
            return;
        }

        if (node instanceof Presentation pres) {
            pres.setNaziv(novoIme);
        } else if (node instanceof Project proj) {
            proj.setTitle(novoIme);
        } else {
            node.setName(novoIme);
        }
        DefaultTreeModel model = (DefaultTreeModel) tree.getModel();
        model.nodeChanged(item);
    }

    public void renameNode(GraffTreeItem treeItem) {
        if (treeItem == null) {
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.NODE_NOT_SELECTED.toString(), TipPoruke.GRESKA);
            return;
        }

        GraffNode node = treeItem.getGraffNode();

        if (node instanceof Workspace) {
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.NODE_CANNOT_BE_RENAMED.toString(), TipPoruke.GRESKA);
            return;
        }
        if (node instanceof Presentation || node instanceof Slide) {
            JDialog izmena = new JDialog(MainFrame.getInstance(), "Preimenovanje", true);
            izmena.setLayout(new BoxLayout(izmena.getContentPane(), BoxLayout.Y_AXIS));
            izmena.setSize(300, 120);
            izmena.setLocationRelativeTo(MainFrame.getInstance());

            JLabel lblNaziv = new JLabel("Naziv:");
            JTextField textField = new JTextField(node.getName());
            JButton btnOk = new JButton("OK");
            JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
            panelBtn.add(btnOk);

            btnOk.addActionListener(e1 -> {
                String novoIme = textField.getText();
                if (novoIme.isEmpty()) {
                    ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.NAME_CANNOT_BE_EMPTY.toString(), TipPoruke.GRESKA);
                    return;
                }
                GraffNode parent = node.getParent();
                if (parent instanceof GraffNodeComposite composite) {
                    for (GraffNode child : composite.getChildren()) {
                        if (child != node && child.getName().equalsIgnoreCase(novoIme)) {
                            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.SAME_NAME_IN_PATH.toString(), TipPoruke.GRESKA);
                            return;
                        }
                    }
                }
                if (node instanceof Presentation pres) {
                    pres.setNaziv(novoIme);
                }
                else if (node instanceof Slide slide) {
                    slide.setNaziv(novoIme);
                }
                else {
                    node.setName(novoIme);
                }

                DefaultTreeModel model = (DefaultTreeModel) MainFrame.getInstance().getGraffTree().getGraffTreeView().getModel();
                model.nodeChanged(treeItem);
                model.reload(treeItem);
                izmena.dispose();

                MainFrame.getInstance().updateDpPanelForCurrentSelection();
            });

            izmena.add(lblNaziv);
            izmena.add(textField);
            izmena.add(panelBtn);
            izmena.setVisible(true);
        } else if (node instanceof Project) {
            JDialog izmena = new JDialog(MainFrame.getInstance(), "Preimenovanje", true);
            izmena.setLayout(new BoxLayout(izmena.getContentPane(), BoxLayout.Y_AXIS));
            izmena.setSize(300, 200);
            izmena.setLocationRelativeTo(MainFrame.getInstance());

            JLabel lblNaziv = new JLabel("Titl:");
            JTextField textFieldTitle = new JTextField(((Project) node).getTitle());
            JLabel lblAutor = new JLabel("Autor:");
            JTextField textFieldAuthor = new JTextField(((Project) node).getAuthor());
            JButton btnOk = new JButton("OK");
            JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
            panelBtn.add(btnOk);

            btnOk.addActionListener(e1 -> {
                String noviTitl = textFieldTitle.getText();
                if (noviTitl.isEmpty()) {
                    ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.NAME_CANNOT_BE_EMPTY.toString(), TipPoruke.GRESKA);
                    return;
                }
                GraffNode parent = node.getParent();
                if (parent instanceof GraffNodeComposite composite) {
                    for (GraffNode child : composite.getChildren()) {
                        if (child != node && ((Project) child).getTitle().equalsIgnoreCase(noviTitl)) {
                            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.SAME_NAME_IN_PATH.toString(), TipPoruke.GRESKA);
                            return;
                        }
                    }
                }
                String noviAutor = textFieldAuthor.getText();//autor moze imati vise projekata
                ((Project) node).setTitle(noviTitl);
                ((Project) node).setAuthor(noviAutor);
                DefaultTreeModel model = (DefaultTreeModel) MainFrame.getInstance().getGraffTree().getGraffTreeView().getModel();
                model.nodeChanged(treeItem);
                izmena.dispose();
            });

            izmena.add(lblNaziv);
            izmena.add(textFieldTitle);
            izmena.add(lblAutor);
            izmena.add(textFieldAuthor);
            izmena.add(panelBtn);
            izmena.setVisible(true);
        }
    }
}
