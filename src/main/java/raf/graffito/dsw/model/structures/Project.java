package raf.graffito.dsw.model.structures;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.tree.view.GraffTreeView;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;
import raf.graffito.dsw.model.decorator.*;
import raf.graffito.dsw.observer.IPublisher;
import raf.graffito.dsw.observer.ISubscriber;
import raf.graffito.dsw.view.PresentationView;
import raf.graffito.dsw.view.SlideView;
import javax.swing.*;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Project extends GraffNodeComposite implements Serializable, IPublisher, GraffColor {
    private String title;
    private String author;
    private int number = 0;
    private GraffColor graffColor;
    private int nextPresentationNum = 1;
    private int nextSlideNum = 1;
    private String filePath;
    private final List<ISubscriber> subscribers = new ArrayList<>();

    public Project(GraffNode parent, String title, String author) {
        super(parent, title);
        this.title = title;
        this.author = author;
        GraffColor base = new SimpleColor(0, 0, 0);
        base = new ColorR(base, 255);
        base = new ColorG(base, 255);
        base = new ColorB(base, 255);
        this.graffColor = base;
    }

    @Override
    public void addChild(GraffNode child) {
        if (child instanceof Presentation pres) {
            // Numerisanje prezentacija
            String base = "Presentation ";
            String newName = base + nextPresentationNum;
            while (findByName(newName) != null) {
                nextPresentationNum++;
                newName = base + nextPresentationNum;
            }
            pres.setNaziv(newName);
            pres.setParent(this);
            super.addChild(pres);
            nextPresentationNum++;
            notifySubscribers();

            MainFrame frame = MainFrame.getInstance();
            if (frame.getCurrProject() == this) {
                SwingUtilities.invokeLater(() -> {
                    frame.updateDpPanelForCurrentSelection();
                });
            }
        } else if (child instanceof Slide slide) {
            // Broj slajda računamo samo u ovom projektu
            int slideNum = 1;
            String base = "Slide ";
            String name = base + slideNum;

            // Proveravamo da li već postoji slajd sa tim imenom u ovom projektu
            boolean exists;
            do {
                exists = false;
                for (GraffNode n : getChildren()) {
                    if (n instanceof Slide s && s.getNaziv().equals(name)) {
                        exists = true;
                        slideNum++;
                        name = base + slideNum;
                        break;
                    }
                }
            } while (exists);

            slide.setNaziv(name);
            slide.setParent(this);
            super.addChild(slide);
            notifySubscribers();
        }
    }

    @Override
    public void removeChild(GraffNode child) {
        super.removeChild(child);
        SwingUtilities.invokeLater(() -> {
            JTabbedPane tabbedPane = MainFrame.getInstance().getTabbedPane();

            // 1. Brisanje taba
            if (child instanceof Slide sl) {
                for (int i = tabbedPane.getTabCount() - 1; i >= 0; i--) {
                    Component comp = tabbedPane.getComponentAt(i);
                    if (comp instanceof SlideView sv && sv.getSlide() == sl) {
                        tabbedPane.remove(i);
                    }
                }
            } else if (child instanceof Presentation pres) {
                for (int i = tabbedPane.getTabCount() - 1; i >= 0; i--) {
                    Component comp = tabbedPane.getComponentAt(i);
                    if (comp instanceof PresentationView pv && pv.getPresentation() == pres) {
                        tabbedPane.remove(i);
                    }
                }
            }

            // 2. Ako je projekat prazan, ukloni ga iz stabla i prikaži obaveštenje
            if (getChildren().isEmpty() && getParent() instanceof Workspace ws) {
                ws.removeChild(this);
                GraffTreeView treeView = MainFrame.getInstance().getGraffTree().getGraffTreeView();
                DefaultTreeModel model = (DefaultTreeModel) treeView.getModel();
                GraffTreeItem root = (GraffTreeItem) model.getRoot();
                GraffTreeItem zaBrisanje = findTreeItem(root, this);
                if (zaBrisanje != null) {
                    model.removeNodeFromParent(zaBrisanje);
                    SwingUtilities.updateComponentTreeUI(treeView);
                }
                ApplicationFramework.getInstance().getMessageGenerator()
                        .generisiPoruku("Projekat je obrisan jer nema vise sadrzaja!", TipPoruke.OBAVESTENJE);
            }
        });
    }

    private GraffTreeItem findTreeItem(GraffTreeItem root, Project project) {
        if (root.getGraffNode().equals(project)) {
            return root;
        }
        for (int i = 0; i < root.getChildCount(); i++) {
            GraffTreeItem pronadjen = findTreeItem((GraffTreeItem) root.getChildAt(i), project);
            if (pronadjen != null) {
                return pronadjen;
            }
        }
        return null;
    }

    public void setTitle(String title) {
        this.title = title;
        super.setName(title);
        notifySubscribers();

        MainFrame frame = MainFrame.getInstance();
        if (frame.getCurrProject() == this) {
            Component selected = frame.getTabbedPane().getSelectedComponent();
            if (selected instanceof SlideView sv) {
                frame.updateDpPanel(sv.getSlide());
            } else if (selected instanceof PresentationView pv) {
                frame.updateDpPanel(pv.getPresentation());
            }
        }
    }

    public void setAuthor(String author) {
        this.author = author;
        notifySubscribers();

        MainFrame frame = MainFrame.getInstance();
        if (frame.getCurrProject() == this) {
            Component selected = frame.getTabbedPane().getSelectedComponent();
            if (selected instanceof SlideView sv) {
                frame.updateDpPanel(sv.getSlide());
            } else if (selected instanceof PresentationView pv) {
                frame.updateDpPanel(pv.getPresentation());
            }
        }
    }

    @Override
    public void addSubscriber(ISubscriber sub) {
        subscribers.add(sub);
    }

    @Override
    public void removeSubscriber(ISubscriber sub) {
        subscribers.remove(sub);
    }

    @Override
    public void notifySubscribers() {
        for (ISubscriber sub : subscribers) {
            sub.updateState();
        }
    }

    public Color getAWTColor() {
        return new Color(graffColor.getR(), graffColor.getG(), graffColor.getB());
    }
    @Override
    public String getColorRGB() {
        return graffColor.getColorRGB();
    }

    @Override
    public void setColorRGB(String colorRGB) {
        graffColor.setColorRGB(colorRGB);
    }

    @Override
    public int getR() {
        return graffColor.getR();
    }

    @Override
    public int getG() {
        return graffColor.getG();
    }

    @Override
    public int getB() {
        return graffColor.getB();
    }

    @Override
    public void setR(int r) {
        graffColor.setR(r);
    }

    @Override
    public void setG(int g) {
        graffColor.setG(g);
    }

    @Override
    public void setB(int b) {
        graffColor.setB(b);
    }
}
