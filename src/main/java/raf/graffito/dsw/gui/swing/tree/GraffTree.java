package raf.graffito.dsw.gui.swing.tree;

import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.tree.view.GraffTreeView;
import raf.graffito.dsw.model.structures.Workspace;


public interface GraffTree {
    GraffTreeView getGraffTreeView();

    GraffTreeView generateTree(Workspace workspace);

    void addChild(GraffTreeItem parent);

    void deleteChild(GraffTreeItem child);

    GraffTreeItem getSelectedNode();
}
