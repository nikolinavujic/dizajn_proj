package raf.graffito.dsw.gui.swing;

import com.sun.tools.javac.Main;
import raf.graffito.dsw.controller.ExitAction;

import javax.swing.*;

public class MyToolBar extends JToolBar {
    private MainFrame mainFrame;

    public MyToolBar(MainFrame mainFrame) {
        super(HORIZONTAL);
        this.mainFrame = mainFrame;
        setFloatable(false);
        init();
    }

    private void init(){
        add(mainFrame.getActionManager().getExitAction());
    }
}
