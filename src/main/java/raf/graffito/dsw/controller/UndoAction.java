package raf.graffito.dsw.controller;

import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.message.TipErrora;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.view.MainFrame;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class UndoAction extends AbstractGraffAction {

    private static final String ICON_PATH = "/images/undo-arrow-icon.png";
    private static final String ACTION_NAME = "Undo";

    public UndoAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.CTRL_MASK));
        putValue(SMALL_ICON, loadIcon(ICON_PATH));
        putValue(NAME, ACTION_NAME);
        putValue(SHORT_DESCRIPTION, ACTION_NAME);
    }

    public void actionPerformed(ActionEvent e) {
        GraffTreeItem selektovaniCvor = MainFrame.getInstance().getGraffTree().getSelectedNode();
        if (selektovaniCvor == null) {
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku(TipErrora.NODE_NOT_SELECTED.toString(), TipPoruke.GRESKA);
            return;
        }
        MainFrame.getInstance().getCommandManager().undo();
    }
}

