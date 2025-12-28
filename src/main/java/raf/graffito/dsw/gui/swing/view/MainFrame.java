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
import raf.graffito.dsw.view.ImagePreviewPanel;

import javax.swing.*;
import java.awt.*;
import java.io.File;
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

            // FIX: Reset currPresentation when selecting a SlideView
            if (comp instanceof SlideView sv) {
                slideView = sv;
                if (sv.getSlide().getParent() instanceof Project) {
                    currPresentation = null; // Clear presentation reference
                    updateDpPanel(sv.getSlide());
                } else if (sv.getSlide().getParent() instanceof Presentation pres) {
                    // If slide is in Presentation, show presentation info
                    currPresentation = pres;
                    updateDpPanel(pres);
                }
                imagePreviewPanel.setSlide(sv.getSlide());
            }
            else if (comp instanceof PresentationView pv) {
                currPresentation = pv.getPresentation();
                slideView = pv.getCurrentSlideView(); // Might be null initially
                updateDpPanel(currPresentation);

                if (slideView != null) {
                    imagePreviewPanel.setSlide(slideView.getSlide());
                } else if (!pv.getPresentation().getChildren().isEmpty()) {
                    // If presentation has slides but none shown yet, use the first one for preview
                    GraffNode firstChild = pv.getPresentation().getChildren().get(0);
                    if (firstChild instanceof Slide firstSlide) {
                        imagePreviewPanel.setSlide(firstSlide);
                    }
                }
            }
        });

        dp = new JPanel(new BorderLayout());
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        lblTab = new JLabel(" ");
        lblProj = new JLabel(" ");
        lblAuthor = new JLabel(" ");
        infoPanel.add(lblTab);
        infoPanel.add(lblProj);
        infoPanel.add(lblAuthor);

        // ===== IMAGE PREVIEW BOX =====
        imagePreviewPanel = new ImagePreviewPanel();

        JScrollPane imageScroll = new JScrollPane(imagePreviewPanel);
        imageScroll.setPreferredSize(new Dimension(120, 0));
        imageScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel maliToolBar = new JPanel();
        maliToolBar.setLayout(new BoxLayout(maliToolBar, BoxLayout.Y_AXIS));

        String[] addBtns = {"Add Image", "Add Logo", "Add Text"};
        for (String name : addBtns) {
            JButton btn = new JButton(name);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            maliToolBar.add(Box.createVerticalStrut(10));
            maliToolBar.add(btn);

            btn.addActionListener(e -> {
                if (slideView == null) return;

                slideView.getStateManager().setModeByName("add", slideView);
                AddState addState = (AddState) slideView.getStateManager().getCurrentState();

                switch (name) {
                    case "Add Image" -> {
                        addState.setAddMode("image");
                        JFileChooser fc = new JFileChooser();
                        if (fc.showOpenDialog(MainFrame.getInstance()) == JFileChooser.APPROVE_OPTION) {
                            File selectedFile = fc.getSelectedFile();
                            addState.setSelectedImageFile(selectedFile);
                            ImageItem tempItem = new ImageItem("Image", null, 0, 0, 150, 120, 0); // slide ćemo dodati kasnije
                            tempItem.setImage(new ImageIcon(selectedFile.getAbsolutePath()).getImage());
                            tempItem.setImagePath(selectedFile.getAbsolutePath());
                            addState.setTempImageItem(tempItem);

                        } else {
                            addState.setAddMode(null);
                            addState.setTempImageItem(null);
                        }
                    }
                    case "Add Logo" -> addState.setAddMode("logo");
                    case "Add Text" -> addState.setAddMode("text");
                }

                slideView.hideOverlay();
            });
        }

        String[] otherBtns = {"Select", "Resize", "Rotate", "Move", "Zoom", "Delete", "Copy"};
        for (String name : otherBtns) {
            JButton btn = new JButton(name);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            maliToolBar.add(Box.createVerticalStrut(10));
            maliToolBar.add(btn);

            btn.addActionListener(e -> {
                if (slideView == null) return;
                switch (name) {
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
            });
        }
        maliToolBar.add(Box.createVerticalStrut(10));

        dp.add(infoPanel, BorderLayout.NORTH);
        dp.add(imageScroll, BorderLayout.CENTER);
        dp.add(maliToolBar, BorderLayout.SOUTH);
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

        // kreiraj tab za prezentaciju
        PresentationView pv = new PresentationView(presentation, tabbedPane);
        tabbedPane.addTab(presentation.getNaziv(), pv);

        // boja od projekta
        if (presentation.getParent() instanceof Project proj) {
            Color c = proj.getAWTColor();
            tabbedPane.setBackgroundAt(tabbedPane.getTabCount() - 1, c);
        }

        tabbedPane.setSelectedComponent(pv);
        currPresentation = presentation;

        SwingUtilities.invokeLater(() -> {
            updateDpPanel(presentation);
            repaint(); // Force repaint to show updated labels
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
        if(presentation == null) return;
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

        // Force UI update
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

        // project view (canvas / pozadina)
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
        }
        else if (selected instanceof PresentationView pv) {
            // update DP samo ako nije aktivan Slide tab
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
            // If slideView exists but no tab is selected, use slideView
            updateDpPanel(slideView.getSlide());
        }
    }

    public void updateDpPanelForCurrentSelection() {
        Component selected = tabbedPane.getSelectedComponent();

        if (selected instanceof SlideView sv) {
            // Only show slide info if it's a direct Slide tab (not inside PresentationView)
            if (sv.getSlide().getParent() instanceof Project) {
                updateDpPanel(sv.getSlide());
            } else {
                // If slide is inside Presentation, show presentation info instead
                Presentation pres = (Presentation) sv.getSlide().getParent();
                updateDpPanel(pres);
            }
            slideView = sv;
        } else if (selected instanceof PresentationView pv) {
            // Always show presentation info for PresentationView tabs
            updateDpPanel(pv.getPresentation());
            currPresentation = pv.getPresentation();
            slideView = pv.getCurrentSlideView();
        } else if (slideView != null) {
            // Fallback logic
            if (slideView.getSlide().getParent() instanceof Project) {
                updateDpPanel(slideView.getSlide());
            } else if (slideView.getSlide().getParent() instanceof Presentation pres) {
                updateDpPanel(pres);
            }
        } else if (currPresentation != null) {
            updateDpPanel(currPresentation);
        }
    }
    // ----------------------------
// VRATI OSNOVNU VELIČINU PROZORA
// ----------------------------
    public Dimension getBaseWindowSize() {
        // možeš koristiti inicijalnu veličinu koju si postavila u initialize()
        Toolkit kit = Toolkit.getDefaultToolkit();
        Dimension screenSize = kit.getScreenSize();
        int width = screenSize.width * 4 / 5;
        int height = screenSize.height * 4 / 5;
        return new Dimension(width, height);
    }

    // ----------------------------
// SKALIRANJE SVIH SLIDEOVA U TRENUTNOM PROJEKTU
// ----------------------------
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

                            // možeš dodati i skaliranje elemenata na slajdu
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

    // POMOĆNA METODA: pronalazi SlideView za dati Slide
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