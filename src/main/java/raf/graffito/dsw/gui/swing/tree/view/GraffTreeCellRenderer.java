package raf.graffito.dsw.gui.swing.tree.view;

import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Workspace;

import javax.swing.*;
import javax.swing.tree.DefaultTreeCellRenderer;
import java.awt.*;
import java.net.URL;

public class GraffTreeCellRenderer extends DefaultTreeCellRenderer {
    public Component getTreCellEditorComponent(JTree arg0, Object arg1, boolean arg2, boolean arg3, boolean arg4, int arg5, boolean arg6){
        super.getTreeCellRendererComponent(arg0, arg1, arg2, arg3, arg4, arg5, arg6);
        URL imageUrl = null;

        if(((GraffTreeItem)arg1).getGraffNode() instanceof Workspace){
            imageUrl = getClass().getResource("/images/tdiagram.gif");
        }
        else if(((GraffTreeItem)arg1).getGraffNode() instanceof Project){
            imageUrl = getClass().getResource("/images/tproject.gif");
        }
        Icon icon = null;
        if(imageUrl != null){
            icon = new ImageIcon(imageUrl);
        }
        setIcon(icon);
        return this;
    }
}
