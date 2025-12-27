package raf.graffito.dsw.gui.swing.view;

import raf.graffito.dsw.controller.ActionManager;
import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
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

        // Space Strategy menu
        JMenu strategyMenu = new JMenu("Space Strategy");
        strategyMenu.setMnemonic(KeyEvent.VK_S);

        JMenuItem strategy1 = new JMenuItem("Strategy 1: Area Sum");
        JMenuItem strategy2 = new JMenuItem("Strategy 2: Pixel Matrix");

        strategy1.addActionListener(e -> {
            if (MainFrame.getInstance().getSlideView() != null) {
                MainFrame.getInstance().getSlideView().setSpaceCheckStrategy("areasum");
                ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Strategy set: Area Sum (ne uzima u obzir preklapanje)", TipPoruke.OBAVESTENJE);
            }
        });

        strategy2.addActionListener(e -> {
            if (MainFrame.getInstance().getSlideView() != null) {
                MainFrame.getInstance().getSlideView().setSpaceCheckStrategy("pixelmatrix");
                ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Strategy set: Pixel Matrix (uzima u obzir preklapanje)", TipPoruke.OBAVESTENJE);
            }
        });

        strategyMenu.add(strategy1);
        strategyMenu.add(strategy2);
        add(strategyMenu);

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
