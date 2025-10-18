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

    public MyMenuBar() {
        actionManager = new ActionManager();
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        ExitAction exitAction = new ExitAction();
        fileMenu.add(exitAction);
        add(fileMenu);
        JMenuItem menuItemAboutUs = new JMenuItem(actionManager.getAboutUs());
        add(menuItemAboutUs);
    }
}
