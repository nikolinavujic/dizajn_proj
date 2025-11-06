package raf.graffito.dsw.gui.swing.view;

import lombok.Getter;
import raf.graffito.dsw.controller.ActionManager;
import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.tree.GraffTree;
import raf.graffito.dsw.gui.swing.tree.GraffTreeImpl;
import raf.graffito.dsw.gui.swing.message.MessageGenerator;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Workspace;
import raf.graffito.dsw.observer.ISubscriber;
import raf.graffito.dsw.view.PresentationView;
import raf.graffito.dsw.view.ProjectView;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

@Getter
public class MainFrame extends JFrame implements ISubscriber {

    // Buduća polja za sve komponente view-a na glavnom prozoru
    private MessageGenerator mg;
    private ActionManager actionManager;
    private GraffTree graffTree;
    private JTabbedPane tabbedPane;
    private JPanel dp;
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

        JPanel lp = new JPanel(new BorderLayout());
        JTree workspaceTree = graffTree.generateTree(ApplicationFramework.getInstance().getGraffRepository().getWorkspace());
        JScrollPane treeScrollPanel = new JScrollPane(workspaceTree);
        lp.add(treeScrollPanel, BorderLayout.CENTER);
        lp.setPreferredSize(new Dimension(165, getHeight()));
        workspaceTree.setRowHeight(20);
        workspaceTree.setToggleClickCount(0);

        tabbedPane = new JTabbedPane();

        dp = new JPanel(new BorderLayout());
        JPanel infoPanel = new JPanel(new GridLayout(3, 1));
        JLabel lblPresentation = new JLabel(" - pres: ");
        JLabel lblProject = new JLabel(" - proj: ");
        JLabel lblAuthor = new JLabel(" - author: ");
        infoPanel.add(lblPresentation);
        infoPanel.add(lblProject);
        infoPanel.add(lblAuthor);
        dp.add(infoPanel, BorderLayout.NORTH);
        dp.setPreferredSize(new Dimension(140, getHeight()));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tabbedPane, dp);
        splitPane.setDividerLocation(0.85);
        splitPane.setResizeWeight(1.0);
        splitPane.setOneTouchExpandable(true);
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, treeScrollPanel, splitPane);

        mainSplit.setDividerLocation(165);
        mainSplit.setResizeWeight(0.0);
        mainSplit.setOneTouchExpandable(true);
        getContentPane().add(mainSplit, BorderLayout.CENTER);
    }

    public void addPresentationTabs(Presentation presentation) {
        String name = presentation.getNaziv();
        for(int i = 0; i < tabbedPane.getTabCount(); i++){
            if(tabbedPane.getTitleAt(i).equals(name)){
                tabbedPane.setSelectedIndex(i);
                return;
            }
        }
        PresentationView presentationView = new PresentationView(presentation, tabbedPane);
        tabbedPane.addTab(name, presentationView);
        tabbedPane.setSelectedComponent(presentationView);
        System.out.println("Otvoren tab BLEEEEE" + name);
    }

    public Presentation getCurrentPresentationProject(Project project){
        for(int i = 0; i < tabbedPane.getTabCount(); i++){
            Component comp = tabbedPane.getComponentAt(i);
            if(comp instanceof PresentationView pv){
                if(pv.getPresentation().getParent() == project){
                    return pv.getPresentation();
                }
            }
        }
        return null;
    }

    public JPanel getDp() {
        return dp;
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
