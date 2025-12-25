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
        // --------- Radio buttons za WindowMode ---------
        WindowModeMediator mediator = new WindowModeMediator();

        // scaling implementor
        ScalingImplementor scaler = new DefaultScalingImplementor();

        // bridge modeovi
        WindowMode normal = new NormalMode(scaler);
        WindowMode fullscreen = new FullscreenMode(scaler);
        WindowMode small = new SmallMode(scaler);

        JRadioButton rbNormal = new JRadioButton("Normal");
        JRadioButton rbFullscreen = new JRadioButton("Fullscreen");
        JRadioButton rbSmall = new JRadioButton("Small");

        rbNormal.setSelected(true);
        mediator.setMode(normal);

        // grupisanje
        ButtonGroup group = new ButtonGroup();
        group.add(rbNormal);
        group.add(rbFullscreen);
        group.add(rbSmall);

        // dodavanje u toolbar
        addSeparator();
        add(rbNormal);
        add(rbFullscreen);
        add(rbSmall);

        // akcije
        rbNormal.addActionListener(e -> mediator.setMode(normal));
        rbFullscreen.addActionListener(e -> mediator.setMode(fullscreen));
        rbSmall.addActionListener(e -> mediator.setMode(small));
    }
}
