package raf.graffito.dsw.gui.swing;

import lombok.Getter;
import raf.graffito.dsw.controller.ActionManager;
import raf.graffito.dsw.model.message.Poruka;
import raf.graffito.dsw.model.message.TipPoruke;
import raf.graffito.dsw.observer.ISubscriber;

import javax.swing.*;
import java.awt.*;

@Getter
public class MainFrame extends JFrame implements ISubscriber<Poruka> {

    // Buduća polja za sve komponente view-a na glavnom prozoru
    private ActionManager actionManager;
    private static MainFrame instance;

    public static MainFrame getInstance() {
        if (instance == null) {
            instance = new MainFrame();
        }
        return instance;
    }

    private MainFrame() {
        initialize();
    }

    private void initialize() {
        Toolkit kit = Toolkit.getDefaultToolkit(); // Toolkit omogućava interakciju sa platformom
        Dimension screenSize = kit.getScreenSize(); // Veličina ekrana
        int screenHeight = screenSize.height;
        int screenWidth = screenSize.width;
        setSize(screenWidth / 2, screenHeight / 2);
        setLocationRelativeTo(null); // Centriranje prozora na ekranu
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Zatvaranje aplikacije pri zatvaranju prozora
        setTitle("Graffito"); // Naslov prozora

        actionManager = new ActionManager();

        MyMenuBar menu = new MyMenuBar(actionManager); // Kreiranje menija
        setJMenuBar(menu); // Postavljanje menija na prozor

        MyToolBar toolBar = new MyToolBar(this); // Kreiranje toolbar-a
        add(toolBar, BorderLayout.NORTH); // Postavljanje toolbar-a na vrh prozora
    }

    @Override
    public void update(Poruka poruka) {
        if(poruka.getType() == TipPoruke.GRESKA){
            JOptionPane.showMessageDialog(this, poruka.getContent(), String.valueOf(poruka.getType()), JOptionPane.ERROR_MESSAGE);
        }
        else if(poruka.getType() == TipPoruke.OBAVESTENJE){
            JOptionPane.showMessageDialog(this, poruka.getContent(), String.valueOf(poruka.getType()), JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
