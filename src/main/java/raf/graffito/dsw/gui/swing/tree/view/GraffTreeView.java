package raf.graffito.dsw.gui.swing.tree.view;

import raf.graffito.dsw.gui.swing.tree.GraffTreeTransferHandler;
import raf.graffito.dsw.gui.swing.tree.controller.GraffTreeCellEditor;
import raf.graffito.dsw.gui.swing.tree.controller.GraffTreeSelectionListener;

import javax.swing.*;
import javax.swing.tree.DefaultTreeModel;

public class GraffTreeView extends JTree {

    public GraffTreeView(DefaultTreeModel defaultTreeModel) {
        setModel(defaultTreeModel);
        GraffTreeCellRenderer gtcr = new GraffTreeCellRenderer();
        addTreeSelectionListener(new GraffTreeSelectionListener());
        setCellEditor(new GraffTreeCellEditor(this, gtcr));
        setCellRenderer(gtcr);
        setEditable(true);

        setDragEnabled(true);
        setDropMode(DropMode.ON_OR_INSERT);
        setTransferHandler(new GraffTreeTransferHandler());
    }
}
