package raf.graffito.dsw.gui.swing.tree;

import raf.graffito.dsw.model.structures.Slide;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;

public class GraffTreeTransferHandler extends TransferHandler {
    @Override
    public int getSourceActions(JComponent c) {
        return MOVE;
    }

    @Override
    protected Transferable createTransferable(JComponent c) {
        if (!(c instanceof JTree tree)) return null;

        TreePath[] paths = tree.getSelectionPaths();
        if (paths == null || paths.length != 1) return null;

        DefaultMutableTreeNode node = (DefaultMutableTreeNode) paths[0].getLastPathComponent();
        if (!(node.getUserObject() instanceof Slide)) return null;

        return new SlidePathTransferable(node);
    }

    @Override
    public boolean canImport(TransferSupport support) {
        if (!support.isDrop() || !(support.getComponent() instanceof JTree tree)) return false;

        JTree.DropLocation dl = (JTree.DropLocation) support.getDropLocation();
        if (dl == null) return false;

        TreePath dropPath = dl.getPath();
        if (dropPath == null) return false;

        DefaultMutableTreeNode targetNode = (DefaultMutableTreeNode) dropPath.getLastPathComponent();

        TreePath selectedPath = tree.getSelectionPath();
        if (selectedPath == null) return false;

        DefaultMutableTreeNode draggedNode = (DefaultMutableTreeNode) selectedPath.getLastPathComponent();
        if (!(draggedNode.getUserObject() instanceof Slide)) return false;

        DefaultMutableTreeNode parent = (DefaultMutableTreeNode) draggedNode.getParent();
        if (parent == null) return false;

        return targetNode.getParent() == parent;
    }

    @Override
    public boolean importData(TransferSupport support) {
        if (!canImport(support)) return false;

        JTree tree = (JTree) support.getComponent();
        DefaultTreeModel model = (DefaultTreeModel) tree.getModel();
        JTree.DropLocation dl = (JTree.DropLocation) support.getDropLocation();
        int childIndex = dl.getChildIndex();

        try {
            SlidePathTransferable transferable = (SlidePathTransferable) support.getTransferable().getTransferData(SlidePathTransferable.SLIDE_PATH_FLAVOR);
            DefaultMutableTreeNode draggedNode = transferable.node;
            DefaultMutableTreeNode parentNode = (DefaultMutableTreeNode) draggedNode.getParent();

            if (parentNode == null) return false;

            int oldIndex = parentNode.getIndex(draggedNode);
            if (childIndex == -1) childIndex = parentNode.getChildCount();
            if (childIndex == oldIndex || childIndex == oldIndex + 1) return false;

            parentNode.remove(oldIndex);
            if (childIndex > oldIndex) childIndex--;
            parentNode.insert(draggedNode, childIndex);

            model.reload(parentNode);
            tree.setSelectionPath(new TreePath(draggedNode.getPath()));

            return true;
        } catch (UnsupportedFlavorException | IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    private static class SlidePathTransferable implements Transferable {
        static final DataFlavor SLIDE_PATH_FLAVOR = new DataFlavor(DefaultMutableTreeNode.class, "Slide TreePath");
        final DefaultMutableTreeNode node;

        SlidePathTransferable(DefaultMutableTreeNode node) {
            this.node = node;
        }

        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{SLIDE_PATH_FLAVOR};
        }

        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return SLIDE_PATH_FLAVOR.equals(flavor);
        }

        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
            if (!isDataFlavorSupported(flavor)) throw new UnsupportedFlavorException(flavor);
            return this;
        }
    }
}
