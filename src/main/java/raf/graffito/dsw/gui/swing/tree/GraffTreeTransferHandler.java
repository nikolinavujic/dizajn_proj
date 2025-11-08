package raf.graffito.dsw.gui.swing.tree;

import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.message.TipErrora;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Slide;

import javax.swing.*;
import javax.swing.tree.*;
import java.awt.datatransfer.*;
import java.io.IOException;

public class GraffTreeTransferHandler extends TransferHandler {

    //Lokalni DataFlavor koji ne koristi serializaciju
    private static final DataFlavor LOCAL_TREE_PATH_FLAVOR;

    static {
        try {
            LOCAL_TREE_PATH_FLAVOR = new DataFlavor(DataFlavor.javaJVMLocalObjectMimeType + ";class=\"" + TreePath[].class.getName() + "\"");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int getSourceActions(JComponent c) {
        return MOVE;
    }

    @Override
    protected Transferable createTransferable(JComponent c) {
        if (!(c instanceof JTree tree)) return null;
        TreePath[] paths = tree.getSelectionPaths();
        if (paths == null || paths.length == 0) return null;

        for (TreePath path : paths) {
            Object node = path.getLastPathComponent();
            if (!(node instanceof GraffTreeItem treeItem)) return null;

            GraffNode graffNode = treeItem.getGraffNode();
            if (!(graffNode instanceof Slide)) {
                ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.NODE_CANNOT_BE_DRAGGED.toString(), TipPoruke.GRESKA);
                return null;
            }
        }

        return new TreePathTransferable(paths);
    }

    @Override
    public boolean canImport(TransferSupport support) {
        if (!support.isDrop() || !(support.getComponent() instanceof JTree)) return false;
        if (!support.isDataFlavorSupported(LOCAL_TREE_PATH_FLAVOR)) return false;

        try {
            Transferable t = support.getTransferable();
            TreePath[] draggedPaths = (TreePath[]) t.getTransferData(LOCAL_TREE_PATH_FLAVOR);
            if (draggedPaths == null || draggedPaths.length == 0) return false;

            JTree.DropLocation dl = (JTree.DropLocation) support.getDropLocation();
            TreePath dropPath = dl.getPath();
            if (dropPath == null) return false;

            GraffTreeItem sourceItem = (GraffTreeItem) draggedPaths[0].getLastPathComponent();
            GraffTreeItem sourceParent = (GraffTreeItem) sourceItem.getParent();

            GraffTreeItem targetItem = (GraffTreeItem) dropPath.getLastPathComponent();

            GraffTreeItem dropParent;
            if (targetItem.getGraffNode() instanceof Slide) {
                dropParent = (GraffTreeItem) targetItem.getParent();
            } else {
                dropParent = targetItem;
            }

            boolean allowed = sourceParent != null && sourceParent.equals(dropParent);

            if (allowed && sourceItem.equals(targetItem)) {
                allowed = false;
            }

            support.setShowDropLocation(allowed);
            return allowed;

        } catch (UnsupportedFlavorException | IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean importData(TransferSupport support) {
        if (!canImport(support)) return false;

        try {
            JTree.DropLocation dl = (JTree.DropLocation) support.getDropLocation();
            TreePath dropPath = dl.getPath();
            int childIndex = dl.getChildIndex();

            Transferable t = support.getTransferable();
            TreePath[] draggedPaths = (TreePath[]) t.getTransferData(LOCAL_TREE_PATH_FLAVOR);

            JTree tree = (JTree) support.getComponent();
            DefaultTreeModel model = (DefaultTreeModel) tree.getModel();

            GraffTreeItem targetItem = (GraffTreeItem) dropPath.getLastPathComponent();

            GraffTreeItem dropParent;
            if (targetItem.getGraffNode() instanceof Slide) {
                dropParent = (GraffTreeItem) targetItem.getParent();
            } else {
                dropParent = targetItem;
            }

            if (childIndex == -1 || childIndex > dropParent.getChildCount()) {
                childIndex = dropParent.getChildCount();
            }

            for (TreePath path : draggedPaths) {
                GraffTreeItem sourceItem = (GraffTreeItem) path.getLastPathComponent();
                GraffTreeItem sourceParent = (GraffTreeItem) sourceItem.getParent();

                if (sourceParent != null && sourceParent.equals(dropParent)) {
                    model.removeNodeFromParent(sourceItem);
                    int safeIndex = Math.min(childIndex, dropParent.getChildCount());
                    model.insertNodeInto(sourceItem, dropParent, safeIndex);
                    childIndex = safeIndex + 1;
                }
            }

            tree.expandPath(dropPath);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    //Custom Transferable koji koristi lokalni flavor (bez serializacije)
    private static class TreePathTransferable implements Transferable {
        private final TreePath[] paths;

        public TreePathTransferable(TreePath[] paths) {
            this.paths = paths;
        }

        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{LOCAL_TREE_PATH_FLAVOR};
        }

        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return LOCAL_TREE_PATH_FLAVOR.equals(flavor);
        }

        @Override
        public Object getTransferData(DataFlavor flavor)
                throws UnsupportedFlavorException {
            if (LOCAL_TREE_PATH_FLAVOR.equals(flavor)) return paths;
            throw new UnsupportedFlavorException(flavor);
        }
    }
}
