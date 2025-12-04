package raf.graffito.dsw.controller;

import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.message.TipErrora;
import raf.graffito.dsw.gui.swing.message.TipPoruke;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class DeleteNodeAction extends AbstractGraffAction {
    private static final String ICON_PATH = "/images/delete1.png";
    private static final String ACTION_NAME = "Delete Node";

    public DeleteNodeAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, ActionEvent.CTRL_MASK));
        putValue(SMALL_ICON, loadIcon(ICON_PATH));
        putValue(NAME, ACTION_NAME);
        putValue(SHORT_DESCRIPTION, ACTION_NAME);
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        GraffTreeItem selektovaniCvor = MainFrame.getInstance().getGraffTree().getSelectedNode();
        if (selektovaniCvor == null) {
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.NODE_NOT_SELECTED.toString(), TipPoruke.GRESKA);
            return;
        }
        MainFrame.getInstance().getGraffTree().deleteChild(selektovaniCvor);
    }
}
