package raf.graffito.dsw.gui.swing.tree.controller;

import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;

import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.TreePath;

public class GraffTreeSelectionListener implements TreeSelectionListener {
    //prikaz koji cvor je izabran
    @Override
    public void valueChanged(TreeSelectionEvent e) {
        TreePath treePath = e.getPath();
        GraffTreeItem treeItemSelected = (GraffTreeItem)treePath.getLastPathComponent();
        System.out.println("Selektovan cvor:" + treeItemSelected.getGraffNode().getName());
        System.out.println("putanja:" + e.getPath());
    }
}
