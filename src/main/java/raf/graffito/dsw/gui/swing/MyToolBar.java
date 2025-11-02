package raf.graffito.dsw.gui.swing;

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
        add(mainFrame.getActionManager().getNewNodeAction());
    }
}
