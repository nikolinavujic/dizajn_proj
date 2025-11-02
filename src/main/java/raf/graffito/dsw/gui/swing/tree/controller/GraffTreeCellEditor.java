package raf.graffito.dsw.gui.swing.tree.controller;

import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.model.message.TipErrora;
import raf.graffito.dsw.model.structures.Workspace;

import javax.swing.*;
import javax.swing.tree.DefaultTreeCellEditor;
import javax.swing.tree.DefaultTreeCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GraffTreeCellEditor extends DefaultTreeCellEditor implements ActionListener {
    private Object clickedOn = null;
    private JTextField edit = null;

    public GraffTreeCellEditor(JTree tree, DefaultTreeCellRenderer renderer) {
        super(tree, renderer);
    }

    public Component getTreCellEditorComponent(JTree arg0, Object arg1, boolean arg2, boolean arg3, boolean arg4, int arg5){
        clickedOn = arg1;
        edit = new JTextField(arg1.toString());
        edit.addActionListener(this);
        return edit;
    }


    public void actionPerformed(ActionEvent e){
        if(clickedOn == null || edit == null) return;

        String novoIme = edit.getText();
        GraffTreeItem kliknutiCvor = (GraffTreeItem) clickedOn;
        if(novoIme.isEmpty()){
            JOptionPane.showMessageDialog(null, TipErrora.NAME_CANNOT_BE_EMPTY);
            return;
        }

        if(kliknutiCvor.getGraffNode() instanceof Workspace){
            JOptionPane.showMessageDialog(null, TipErrora.WORKSPACE_CANNOT_BE_RENAMED);
        }
        else kliknutiCvor.setName(novoIme);
    }
}
