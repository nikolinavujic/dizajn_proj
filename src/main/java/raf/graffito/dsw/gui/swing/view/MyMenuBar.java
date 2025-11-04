package raf.graffito.dsw.gui.swing.view;

import raf.graffito.dsw.controller.ActionManager;

import javax.swing.*;
import java.awt.event.KeyEvent;

public class MyMenuBar extends JMenuBar {
    private ActionManager actionManager;

    public MyMenuBar(ActionManager actionManager) {
        this.actionManager = actionManager;
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        fileMenu.add(actionManager.getExitAction());
        fileMenu.add(actionManager.getNewNodeAction());
        fileMenu.add(actionManager.getDeleteNodeAction());
        fileMenu.add(actionManager.getChangeNameAction());
        add(fileMenu);
        JMenuItem menuItemAboutUs = new JMenuItem(actionManager.getAboutUs());
        add(menuItemAboutUs);
    }
}
