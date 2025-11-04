package raf.graffito.dsw.gui.swing.view;

import lombok.Getter;
import raf.graffito.dsw.controller.ActionManager;
import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.tree.GraffTree;
import raf.graffito.dsw.gui.swing.tree.GraffTreeImpl;
import raf.graffito.dsw.gui.swing.message.MessageGenerator;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.observer.ISubscriber;

import javax.swing.*;
import java.awt.*;

@Getter
public class MainFrame extends JFrame implements ISubscriber {

    // Buduća polja za sve komponente view-a na glavnom prozoru
    private MessageGenerator mg;
    private ActionManager actionManager;
    private GraffTree graffTree;
    private static MainFrame instance;

    private MainFrame() {
        actionManager = new ActionManager();
        graffTree = new GraffTreeImpl();
    }

    public static MainFrame getInstance() {
        if (instance == null) {
            instance = new MainFrame();
            instance.initialize();
        }
        return instance;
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

        MyMenuBar menu = new MyMenuBar(actionManager); // Kreiranje menija
        setJMenuBar(menu); // Postavljanje menija na prozor

        MyToolBar toolBar = new MyToolBar(this); // Kreiranje toolbar-a
        add(toolBar, BorderLayout.NORTH); // Postavljanje toolbar-a na vrh prozora

        JTree workspace = graffTree.generateTree(ApplicationFramework.getInstance().getGraffRepository().getWorkspace());
        JPanel dp = new JPanel();
        JScrollPane scrollPane = new JScrollPane(workspace);
        scrollPane.setMaximumSize(new Dimension(200, 150));
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollPane, dp);
        getContentPane().add(splitPane, BorderLayout.CENTER);
        splitPane.setDividerLocation(250);
        splitPane.setOneTouchExpandable(true);
    }

    public void setMg(MessageGenerator mg){
        this.mg = mg;
        mg.addSubscriber(this);
    }

    @Override
    public void updateState() {
        if(mg == null) return;
        if(mg.getType() == TipPoruke.GRESKA){
            JOptionPane.showMessageDialog(this, mg.getContent(), String.valueOf(mg.getType()), JOptionPane.ERROR_MESSAGE);
        }
        else if(mg.getType() == TipPoruke.OBAVESTENJE){
            JOptionPane.showMessageDialog(this, mg.getContent(), String.valueOf(mg.getType()), JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
