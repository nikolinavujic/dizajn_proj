package raf.graffito.dsw.gui.swing.view;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.controller.ActionManager;
import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.tree.GraffTree;
import raf.graffito.dsw.gui.swing.tree.GraffTreeImpl;
import raf.graffito.dsw.gui.swing.message.MessageGenerator;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.observer.ISubscriber;
import raf.graffito.dsw.view.PresentationView;

import javax.swing.*;
import java.awt.*;

@Getter
@Setter
public class MainFrame extends JFrame implements ISubscriber {
    private MessageGenerator mg;
    private ActionManager actionManager;
    private GraffTree graffTree;
    private JTabbedPane tabbedPane;
    private JPanel dp;
    private JLabel lblPrez;
    private JLabel lblProj;
    private JLabel lblAuthor;
    private Presentation currPresentation;
    private Project currProject;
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
        Toolkit kit = Toolkit.getDefaultToolkit();
        Dimension screenSize = kit.getScreenSize();
        int screenHeight = screenSize.height;
        int screenWidth = screenSize.width;
        setSize(screenWidth * 4 / 5, screenHeight * 4 / 5);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Graffito");

        MyMenuBar menu = new MyMenuBar(actionManager);
        setJMenuBar(menu);

        MyToolBar toolBar = new MyToolBar(this);
        add(toolBar, BorderLayout.NORTH);

        JPanel lp = new JPanel(new BorderLayout());
        JTree workspaceTree = graffTree.generateTree(ApplicationFramework.getInstance().getGraffRepository().getWorkspace());
        JScrollPane treeScrollPanel = new JScrollPane(workspaceTree);
        lp.add(treeScrollPanel, BorderLayout.CENTER);
        lp.setPreferredSize(new Dimension(165, getHeight()));
        workspaceTree.setRowHeight(20);
        workspaceTree.setToggleClickCount(0);

        tabbedPane = new JTabbedPane();
        tabbedPane.addChangeListener(e -> {
            Component comp = tabbedPane.getSelectedComponent();
            if (comp instanceof PresentationView pv) {
                currPresentation = pv.getPresentation();
                updateDpPanel(currPresentation);
            }
        });

        dp = new JPanel(new BorderLayout());
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        lblPrez = new JLabel(" - Presentation: ");
        lblProj = new JLabel(" - Project: ");
        lblAuthor = new JLabel(" - Author: ");
        infoPanel.add(lblPrez);
        infoPanel.add(lblProj);
        infoPanel.add(lblAuthor);
        JPanel maliToolbar  = new JPanel();
        maliToolbar.setLayout(new BoxLayout(maliToolbar, BoxLayout.Y_AXIS));
        JButton nesto = new JButton("Nesto1");
        JButton nesto1 = new JButton("nesto2");
        JButton nesto3 = new JButton("nesto3");
        JButton nesto4 = new JButton("Nesto1");
        JButton nesto15 = new JButton("nesto2");
        JButton nesto31 = new JButton("nesto3");
        JButton nesto12 = new JButton("Nesto1");
        JButton nesto14 = new JButton("nesto2");
        JButton nesto34 = new JButton("nesto3");
        JButton nesto43 = new JButton("Nesto1");
        JButton nesto1412 = new JButton("nesto2");
        JButton nesto312 = new JButton("nesto3");
        maliToolbar.add(nesto);
        maliToolbar.add(nesto1);
        maliToolbar.add(nesto3);
        maliToolbar.add(nesto4);
        maliToolbar.add(nesto15);
        maliToolbar.add(nesto31);
        maliToolbar.add(nesto12);
        maliToolbar.add(nesto34);
        maliToolbar.add(nesto312);

        dp.add(infoPanel, BorderLayout.NORTH);
        dp.add(maliToolbar, BorderLayout.SOUTH);
        dp.setPreferredSize(new Dimension(250, getHeight()));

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
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            Component comp = tabbedPane.getComponentAt(i);
            if (comp instanceof PresentationView pv && pv.getPresentation() == presentation) {
                tabbedPane.setSelectedComponent(pv);
                currPresentation = presentation;
                updateDpPanel(presentation);
                return;
            }
        }
        PresentationView presentationView = new PresentationView(presentation, tabbedPane);
        tabbedPane.addTab(presentation.getNaziv(), presentationView);
        if (presentation.getParent() instanceof Project proj) {
            Color tabColor = proj.getAWTColor();
            int newTabIndex = tabbedPane.getTabCount() - 1;
            tabbedPane.setBackgroundAt(newTabIndex, tabColor);
        }
        tabbedPane.setSelectedComponent(presentationView);
        presentationView.updateState();
        currPresentation = presentation;
    }

    public void updateDpPanel(Presentation presentation) {
        lblPrez.setText(" - Presentation: " + presentation.getNaziv());
        if (presentation != null && presentation.getParent() instanceof Project proj) {
            lblProj.setText(" - Project: " + proj.getTitle());
            lblAuthor.setText(" - Author: " + proj.getAuthor());
        }
    }

    public void updateProjectTabsColor(Project project) {
        Color newColor = project.getAWTColor();
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            Component comp = tabbedPane.getComponentAt(i);
            if (comp instanceof PresentationView pv) {
                if (pv.getPresentation().getParent() == project) {
                    tabbedPane.setBackgroundAt(i, newColor);
                }
            }
        }
    }

    public void setMg(MessageGenerator mg) {
        this.mg = mg;
        mg.addSubscriber(this);
    }

    @Override
    public void updateState() {
        if (mg == null) return;
        if (mg.getType() == TipPoruke.GRESKA) {
            JOptionPane.showMessageDialog(this, mg.getContent(), String.valueOf(mg.getType()), JOptionPane.ERROR_MESSAGE);
        } else if (mg.getType() == TipPoruke.OBAVESTENJE) {
            JOptionPane.showMessageDialog(this, mg.getContent(), String.valueOf(mg.getType()), JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
