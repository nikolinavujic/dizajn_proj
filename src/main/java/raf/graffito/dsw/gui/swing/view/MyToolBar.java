package raf.graffito.dsw.gui.swing.view;

import raf.graffito.dsw.model.bridge.*;

import javax.swing.*;

public class MyToolBar extends JToolBar {
    private MainFrame mainFrame;

    public MyToolBar(MainFrame mainFrame) {
        super(HORIZONTAL);
        this.mainFrame = mainFrame;
        setFloatable(false);
        init();
    }

    private void init() {
        add(mainFrame.getActionManager().getExitAction());
        add(mainFrame.getActionManager().getNewNodeAction());
        add(mainFrame.getActionManager().getDeleteNodeAction());
        add(mainFrame.getActionManager().getChangeNameAction());
        add(mainFrame.getActionManager().getUndoAction());
        add(mainFrame.getActionManager().getRedoAction());
        add(mainFrame.getActionManager().getSaveProjectAction());
        add(mainFrame.getActionManager().getSaveAsProjectAction());
        add(mainFrame.getActionManager().getSaveTemplateAction());
        add(mainFrame.getActionManager().getLoadProjectAction());
        add(mainFrame.getActionManager().getLoadTemplateAction());
    }
}
