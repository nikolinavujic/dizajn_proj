package raf.graffito.dsw.controller;

import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.message.TipErrora;
import raf.graffito.dsw.gui.swing.message.TipPoruke;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class NewNodeAction extends AbstractGraffAction {
    private static final String ICON_PATH = "/images/plus.png";
    private static final String ACTION_NAME = "New Node";

    public NewNodeAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));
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
        MainFrame.getInstance().getGraffTree().addChild(selektovaniCvor);
    }
}
