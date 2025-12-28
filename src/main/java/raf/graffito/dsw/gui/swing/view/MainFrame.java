package raf.graffito.dsw.gui.swing.view;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.gui.swing.command.CommandManager;
import raf.graffito.dsw.controller.ActionManager;
import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.tree.GraffTree;
import raf.graffito.dsw.gui.swing.tree.GraffTreeImpl;
import raf.graffito.dsw.gui.swing.message.MessageGenerator;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.observer.ISubscriber;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.prototype.ImageItem;
import raf.graffito.dsw.state.AddState;
import raf.graffito.dsw.view.PresentationView;
import raf.graffito.dsw.view.ProjectView;
import raf.graffito.dsw.view.SlideView;
import raf.graffito.dsw.model.proxy.ImagePreviewPanel;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
public class MainFrame extends JFrame implements ISubscriber {
    private MessageGenerator mg;
    private ActionManager actionManager;
    private GraffTree graffTree;
    private JTabbedPane tabbedPane;
    private JPanel dp;
    private JLabel lblTab;
    private JLabel lblProj;
    private JLabel lblAuthor;
    private Presentation currPresentation;
    private Project currProject;
    private SlideView slideView;
    private ProjectView projectView;
    private static MainFrame instance;
    private JButton btnRotateLeftOverlay;
    private JButton btnRotateRightOverlay;
    private JFileChooser fileChooser;
    private ImagePreviewPanel imagePreviewPanel;
    private Dimension baseWindowSize;

    private final Map<Project, ProjectView> projectViews = new HashMap<>();

    private final CommandManager commandManager = new CommandManager();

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
        baseWindowSize = new Dimension(screenSize.width * 4 / 5, screenSize.height * 4 / 5);
        setSize(baseWindowSize);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Graffito");

        setJMenuBar(new MyMenuBar(actionManager));
        add(new MyToolBar(this), BorderLayout.NORTH);

        JPanel lp = new JPanel(new BorderLayout());
        JTree workspaceTree = graffTree.generateTree(ApplicationFramework.getInstance().getGraffRepository().getWorkspace());
        JScrollPane treeScrollPanel = new JScrollPane(workspaceTree);
        lp.add(treeScrollPanel, BorderLayout.CENTER);
        lp.setPreferredSize(new Dimension(165, getHeight()));

        tabbedPane = new JTabbedPane();
        tabbedPane.addChangeListener(e -> {
            Component comp = tabbedPane.getSelectedComponent();

            if (comp instanceof SlideView sv) {
                slideView = sv;
                if (sv.getSlide().getParent() instanceof Project) {
                    currPresentation = null;
                    updateDpPanel(sv.getSlide());
                } else if (sv.getSlide().getParent() instanceof Presentation pres) {
                    currPresentation = pres;
                    updateDpPanel(pres);
                }
                imagePreviewPanel.setSlide(sv.getSlide());
            } else if (comp instanceof PresentationView pv) {
                currPresentation = pv.getPresentation();
                slideView = pv.getCurrentSlideView();
                updateDpPanel(currPresentation);

                if (slideView != null) {
                    imagePreviewPanel.setSlide(slideView.getSlide());
                } else if (!pv.getPresentation().getChildren().isEmpty()) {
                    GraffNode firstChild = pv.getPresentation().getChildren().get(0);
                    if (firstChild instanceof Slide firstSlide) {
                        imagePreviewPanel.setSlide(firstSlide);
                    }
                }
            }
        });

        dp = new JPanel(new BorderLayout());
        dp.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Info"));
        lblTab = new JLabel(" ");
        lblProj = new JLabel(" ");
        lblAuthor = new JLabel(" ");
        infoPanel.add(lblTab);
        infoPanel.add(lblProj);
        infoPanel.add(lblAuthor);

        imagePreviewPanel = new ImagePreviewPanel();
        imagePreviewPanel.setBorder(BorderFactory.createTitledBorder("Image Preview"));

        JScrollPane imageScroll = new JScrollPane(imagePreviewPanel);
        imageScroll.setPreferredSize(new Dimension(100, 150)); // SUŽENO
        imageScroll.setMinimumSize(new Dimension(100, 150));
        imageScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        imageScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        JPanel maliToolBar = new JPanel(new BorderLayout());
        maliToolBar.setBorder(BorderFactory.createTitledBorder("Tools"));
        JPanel toolGridPanel = new JPanel(new GridLayout(2, 5, 6, 6));
        toolGridPanel.setMaximumSize(new Dimension(120, 300));
        toolGridPanel.setPreferredSize(new Dimension(120, 300));
        toolGridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Map<String, String> buttonIcons = new HashMap<>();
        buttonIcons.put("Add Image", "/images/addimage.png");
        buttonIcons.put("Add Logo", "/images/addlogo.png");
        buttonIcons.put("Add Text", "/images/addtext.png");
        buttonIcons.put("Select", "/images/select.png");
        buttonIcons.put("Resize", "/images/resize.png");
        buttonIcons.put("Rotate", "/images/rotate.png");
        buttonIcons.put("Move", "/images/move.png");
        buttonIcons.put("Zoom", "/images/zoom.png");
        buttonIcons.put("Delete", "/images/delete.png");
        buttonIcons.put("Copy", "/images/copy.png");

        String[] allButtons = {
                "Add Image", "Add Logo", "Add Text", "Select", "Resize",
                "Rotate", "Move", "Zoom", "Delete", "Copy"
        };

        for (String name : allButtons) {
            JButton btn = createIconButton(name, buttonIcons.get(name));

            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setOpaque(false);

            Dimension d = new Dimension(48, 48);
            wrapper.setPreferredSize(d);
            wrapper.setMinimumSize(d);
            wrapper.setMaximumSize(d);

            wrapper.add(btn);
            toolGridPanel.add(wrapper);
        }


        maliToolBar.add(toolGridPanel, BorderLayout.CENTER);
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.add(imageScroll, BorderLayout.NORTH);
        centerPanel.add(maliToolBar, BorderLayout.CENTER);

        dp.add(infoPanel, BorderLayout.NORTH);
        dp.add(centerPanel, BorderLayout.CENTER);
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

    private JButton createIconButton(String name, String iconPath) {
        JButton btn = new JButton();

        Dimension d = new Dimension(42, 54);
        btn.setPreferredSize(d);
        btn.setMinimumSize(d);
        btn.setMaximumSize(d);

        if (iconPath != null) {
            URL iconUrl = getClass().getResource(iconPath);
            if (iconUrl != null) {
                ImageIcon icon = new ImageIcon(iconUrl);
                Image scaled = icon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
                btn.setIcon(new ImageIcon(scaled));
            }
        }

        btn.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setFocusable(false);

        btn.setHorizontalAlignment(SwingConstants.CENTER);
        btn.setVerticalAlignment(SwingConstants.CENTER);
        btn.setMargin(new Insets(6, 2, 6, 2));

        btn.setToolTipText(name);

        btn.addActionListener(e -> handleToolbarButtonClick(name));

        return btn;
    }

    private void handleToolbarButtonClick(String name) {
        if (slideView == null) return;
        switch (name) {
            case "Add Image" -> {
                slideView.getStateManager().setModeByName("add", slideView);
                AddState addState = (AddState) slideView.getStateManager().getCurrentState();
                addState.setAddMode("image");
                JFileChooser fc = new JFileChooser();
                if (fc.showOpenDialog(MainFrame.getInstance()) == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = fc.getSelectedFile();
                    addState.setSelectedImageFile(selectedFile);
                    ImageItem tempItem = new ImageItem("Image", null, 0, 0, 150, 120, 0);
                    tempItem.setImage(new ImageIcon(selectedFile.getAbsolutePath()).getImage());
                    tempItem.setImagePath(selectedFile.getAbsolutePath());
                    addState.setTempImageItem(tempItem);
                } else {
                    addState.setAddMode(null);
                    addState.setTempImageItem(null);
                }
                slideView.hideOverlay();
            }
            case "Add Logo" -> {
                slideView.getStateManager().setModeByName("add", slideView);
                AddState addState = (AddState) slideView.getStateManager().getCurrentState();
                addState.setAddMode("logo");
                slideView.hideOverlay();
            }
            case "Add Text" -> {
                slideView.getStateManager().setModeByName("add", slideView);
                AddState addState = (AddState) slideView.getStateManager().getCurrentState();
                addState.setAddMode("text");
                slideView.hideOverlay();
            }
            case "Select" -> {
                slideView.getStateManager().setModeByName("select", slideView);
                slideView.hideOverlay();
            }
            case "Resize" -> {
                slideView.getStateManager().setModeByName("resize", slideView);
                slideView.hideOverlay();
            }
            case "Rotate" -> {
                slideView.getStateManager().setModeByName("rotate", slideView);
                slideView.showOverlay();
            }
            case "Move" -> {
                slideView.getStateManager().setModeByName("move", slideView);
                slideView.hideOverlay();
            }
            case "Zoom" -> {
                slideView.getStateManager().setModeByName("zoom", slideView);
                slideView.hideOverlay();
            }
            case "Delete" -> {
                slideView.getStateManager().setModeByName("delete", slideView);
                slideView.hideOverlay();
            }
            case "Copy" -> {
                slideView.getStateManager().setModeByName("copy", slideView);
                slideView.hideOverlay();
            }
        }
    }

    public ProjectView getOrCreateProjectView(Project project) {
        if (projectViews.containsKey(project)) {
            return projectViews.get(project);
        }

        ProjectView pv = new ProjectView(project);
        projectViews.put(project, pv);
        project.addSubscriber(pv);
        return pv;
    }

    public void removeProjectView(Project project) {
        ProjectView pv = projectViews.remove(project);
        if (pv != null) {
            project.removeSubscriber(pv);
        }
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

        PresentationView pv = new PresentationView(presentation, tabbedPane);
        tabbedPane.addTab(presentation.getNaziv(), pv);

        if (presentation.getParent() instanceof Project proj) {
            Color c = proj.getAWTColor();
            tabbedPane.setBackgroundAt(tabbedPane.getTabCount() - 1, c);
        }

        tabbedPane.setSelectedComponent(pv);
        currPresentation = presentation;

        SwingUtilities.invokeLater(() -> {
            updateDpPanel(presentation);
            repaint();
        });

        if (pv.getCurrentSlideView() != null) {
            imagePreviewPanel.setSlide(pv.getCurrentSlideView().getSlide());
        }
    }

    public void addSlideTabs(Slide slide) {
        if (!(slide.getParent() instanceof Project)) {
            return;
        }

        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            Component comp = tabbedPane.getComponentAt(i);
            if (comp instanceof SlideView sv && sv.getSlide() == slide) {
                tabbedPane.setSelectedComponent(sv);
                slideView = sv;
                updateDpPanel(slide);
                return;
            }
        }

        SlideView slideV = new SlideView(slide);
        tabbedPane.addTab(slide.getNaziv(), slideV);
        slideV.setTree((GraffTreeImpl) graffTree);

        imagePreviewPanel.setSlide(slide);

        if (slide.getParent() instanceof Project proj) {
            Color tabColor = proj.getAWTColor();
            int newTabIndex = tabbedPane.getTabCount() - 1;
            tabbedPane.setBackgroundAt(newTabIndex, tabColor);
        }

        tabbedPane.setSelectedComponent(slideV);
        slideView = slideV;
        updateDpPanel(slide);

        SwingUtilities.invokeLater(() -> {
            updateDpPanel(slide);
        });
    }

    public void showSlide(Slide slide) {
        if (currPresentation == null) return;

        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            Component comp = tabbedPane.getComponentAt(i);
            if (comp instanceof PresentationView pv && pv.getPresentation() == slide.getParent()) {
                tabbedPane.setSelectedComponent(pv);
                pv.showSlide(slide);
                currPresentation = pv.getPresentation();

                imagePreviewPanel.setSlide(slide);

                return;
            }
        }
    }


    public void updateDpPanel(Presentation presentation) {
        if (presentation == null) return;
        lblTab.setText(" - Presentation: " + presentation.getNaziv());
        if (presentation != null && presentation.getParent() instanceof Project proj) {
            lblProj.setText(" - Project: " + proj.getTitle());
            lblAuthor.setText(" - Author: " + proj.getAuthor());
        }

        lblTab.revalidate();
        lblTab.repaint();
        lblProj.revalidate();
        lblProj.repaint();
        lblAuthor.revalidate();
        lblAuthor.repaint();
    }

    public void updateDpPanel(Slide slide) {
        if (slide.getParent() instanceof Project proj) {
            lblTab.setText(" - Slide: " + slide.getNaziv());
            lblProj.setText(" - Project: " + proj.getTitle());
            lblAuthor.setText(" - Author: " + proj.getAuthor());
        }
    }

    public void refreshDpPanel() {
        Component selected = tabbedPane.getSelectedComponent();

        if (selected instanceof SlideView sv) {
            updateDpPanel(sv.getSlide());
        } else if (selected instanceof PresentationView pv) {
            updateDpPanel(pv.getPresentation());
        } else if (currPresentation != null) {
            updateDpPanel(currPresentation);
        }

        lblTab.repaint();
        lblProj.repaint();
        lblAuthor.repaint();
        dp.repaint();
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

    public void refreshProjectTabs(Project proj) {
        tabbedPane.removeAll();

        getOrCreateProjectView(proj);

        for (GraffNode child : proj.getChildren()) {
            if (child instanceof Presentation pres) {
                addPresentationTabs(pres);
            } else if (child instanceof Slide sl) {
                addSlideTabs(sl);
            }
        }

        updateProjectTabsColor(proj);

        if (!proj.getChildren().isEmpty()) {
            SwingUtilities.invokeLater(() -> {
                updateDpPanelForCurrentSelection();
            });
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

        Component selected = tabbedPane.getSelectedComponent();

        if (selected instanceof SlideView sv) {
            updateDpPanel(sv.getSlide());
        } else if (selected instanceof PresentationView pv) {
            if (slideView == null || tabbedPane.getSelectedComponent() == pv) {
                updateDpPanel(pv.getPresentation());
            }
        }

        if (currProject != null) {
            updateDpPanelBasedOnCurrentSelection();
        }
    }

    public void updateDpPanelBasedOnCurrentSelection() {
        Component selected = tabbedPane.getSelectedComponent();

        if (selected == null && slideView != null) {
            updateDpPanel(slideView.getSlide());
        }
    }

    public void updateDpPanelForCurrentSelection() {
        Component selected = tabbedPane.getSelectedComponent();

        if (selected instanceof SlideView sv) {
            if (sv.getSlide().getParent() instanceof Project) {
                updateDpPanel(sv.getSlide());
            } else {
                Presentation pres = (Presentation) sv.getSlide().getParent();
                updateDpPanel(pres);
            }
            slideView = sv;
        } else if (selected instanceof PresentationView pv) {
            updateDpPanel(pv.getPresentation());
            currPresentation = pv.getPresentation();
            slideView = pv.getCurrentSlideView();
        } else if (slideView != null) {
            if (slideView.getSlide().getParent() instanceof Project) {
                updateDpPanel(slideView.getSlide());
            } else if (slideView.getSlide().getParent() instanceof Presentation pres) {
                updateDpPanel(pres);
            }
        } else if (currPresentation != null) {
            updateDpPanel(currPresentation);
        }
    }

    public Dimension getBaseWindowSize() {
        Toolkit kit = Toolkit.getDefaultToolkit();
        Dimension screenSize = kit.getScreenSize();
        int width = screenSize.width * 4 / 5;
        int height = screenSize.height * 4 / 5;
        return new Dimension(width, height);
    }

    public void scaleSlides(double factor) {
        if (currProject == null) return;

        for (GraffNode child : currProject.getChildren()) {
            if (child instanceof Presentation pres) {
                for (GraffNode slideNode : pres.getChildren()) {
                    if (slideNode instanceof Slide sl) {
                        SlideView sv = findSlideView(sl);
                        if (sv != null) {
                            // skaliranje SlideView-a
                            int newWidth = (int) (baseWindowSize.width * factor);
                            int newHeight = (int) (baseWindowSize.height * factor);
                            sv.setPreferredSize(new Dimension(newWidth, newHeight));
                            sv.revalidate();
                            sv.repaint();

                            for (ElementItem el : sl.getElements()) {
                                int newElW = (int) (el.getInitialWidth() * factor);
                                int newElH = (int) (el.getInitialHeight() * factor);
                                el.setWidth(newElW);
                                el.setHeight(newElH);

                                int newX = (int) (el.getX() * factor);
                                int newY = (int) (el.getY() * factor);
                                el.setX(newX);
                                el.setY(newY);
                            }

                            sv.repaint();
                        }
                    }
                }
            }
        }
    }

    private SlideView findSlideView(Slide slide) {
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            Component comp = tabbedPane.getComponentAt(i);
            if (comp instanceof SlideView sv && sv.getSlide() == slide) {
                return sv;
            }
        }
        return null;
    }
}
