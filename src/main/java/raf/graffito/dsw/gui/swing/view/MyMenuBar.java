package raf.graffito.dsw.gui.swing.view;

import raf.graffito.dsw.controller.ActionManager;
import raf.graffito.dsw.model.bridge.*;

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

        add(rbNormal);
        add(rbFullscreen);
        add(rbSmall);

        // akcije
        rbNormal.addActionListener(e -> mediator.setMode(normal));
        rbFullscreen.addActionListener(e -> mediator.setMode(fullscreen));
        rbSmall.addActionListener(e -> mediator.setMode(small));
    }
}
