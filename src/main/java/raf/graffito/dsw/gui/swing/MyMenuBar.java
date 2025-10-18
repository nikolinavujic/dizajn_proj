package raf.graffito.dsw.gui.swing;



import raf.graffito.dsw.controller.AboutUs;
import raf.graffito.dsw.controller.ActionManager;
import raf.graffito.dsw.controller.ExitAction;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;

public class MyMenuBar extends JMenuBar {
    private ActionManager actionManager;

    public MyMenuBar(ActionManager actionManager) {
        this.actionManager = actionManager;
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        fileMenu.add(actionManager.getExitAction());
        add(fileMenu);
        JMenuItem menuItemAboutUs = new JMenuItem(actionManager.getAboutUs());
        add(menuItemAboutUs);
    }
}
