package raf.graffito.dsw.controller;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

public class ExitAction extends AbstractGraffAction {

    private static final String ICON_PATH = "/images/exit.png";
    private static final String ACTION_NAME = "Exit";

    public ExitAction() {
        //Ako bude posle problem, moze se napisati InputEvent umesto ActionEvent
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon(ICON_PATH));
        putValue(NAME, ACTION_NAME);
        putValue(SHORT_DESCRIPTION, ACTION_NAME);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        System.exit(0);
    }
}
    