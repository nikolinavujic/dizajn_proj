package raf.graffito.dsw.gui.swing.tree.model;

import lombok.Getter;
import raf.graffito.dsw.model.composite.GraffNode;

import javax.swing.tree.DefaultMutableTreeNode;

@Getter

public class GraffTreeItem extends DefaultMutableTreeNode {
    private final GraffNode graffNode;

    public GraffTreeItem(GraffNode graffNode) {
        this.graffNode = graffNode;
    }

    public void setName(String name) {
        this.graffNode.setName(name);
    }

    @Override
    public String toString() {
        if (graffNode == null) return "null";
        return graffNode.getName();
    }
}
