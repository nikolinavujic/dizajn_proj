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

    private int nextPresentationNum = 1;
    private int nextSlideNum = 1;
    private GraffColor graffColor;

    private final List<ISubscriber> subscribers = new ArrayList<>();

    public Project(GraffNode parent, String title, String author) {
        super(parent, title);
        this.title = title;
        this.author = author;

        GraffColor base = new SimpleColor();
        base = new ColorR(base);
        base = new ColorG(base);
        base = new ColorB(base);
        this.graffColor = base;
    }

    @Override
    public void addChild(GraffNode child) {
        if (child instanceof Presentation presentation) {
            while (true) {
                String newName = "Presentation " + nextPresentationNum;
                if (!existsChildByName(newName)) {
                    presentation.setNaziv(newName);
                    presentation.setName(newName);
                    presentation.setParent(this);
                    super.addChild(presentation);
                    nextPresentationNum++;
                    number += presentation.getChildren().size();
                    break;
                }
                nextPresentationNum++;
            }
        } else if (child instanceof Slide slide) {
            while (true) {
                String newName = "Slide " + nextSlideNum;
                if (!existsChildByName(newName)) {
                    slide.setNaziv(newName);
                    slide.setName(newName);
                    slide.setParent(this);
                    super.addChild(slide);
                    nextSlideNum++;
                    number++;
                    break;
                }
                nextSlideNum++;
            }
        }
    }

    @Override
    public void removeChild(GraffNode child) {
        super.removeChild(child);
        if (getChildren().isEmpty() && getParent() instanceof Workspace ws) {
            ws.removeChild(this);
            SwingUtilities.invokeLater(() -> {
                GraffTreeView treeView = MainFrame.getInstance().getGraffTree().getGraffTreeView();
                DefaultTreeModel model = (DefaultTreeModel) treeView.getModel();
                GraffTreeItem root = (GraffTreeItem) model.getRoot();
                GraffTreeItem zaBrisanje = findTreeItem(root, this);
                if (zaBrisanje != null) {
                    model.removeNodeFromParent(zaBrisanje);
                    SwingUtilities.updateComponentTreeUI(treeView);
                }
            });
            ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Projekat je obrisan jer nema vise sadrzaja!", TipPoruke.OBAVESTENJE);
        }
    }

    private boolean existsChildByName(String naziv) {
        return getChildren().stream().anyMatch(c -> c.getName().equalsIgnoreCase(naziv));
    }

    private GraffTreeItem findTreeItem(GraffTreeItem root, Project project) {
        if (root.getGraffNode().equals(project)) return root;
        for (int i = 0; i < root.getChildCount(); i++) {
            GraffTreeItem pronadjen = findTreeItem((GraffTreeItem) root.getChildAt(i), project);
            if (pronadjen != null) return pronadjen;
        }
        return null;
    }


    public void setTitle(String title) {
        this.title = title;
        super.setName(title);
        notifySubscribers();
    }

    public void setAuthor(String author) {
        this.author = author;
        notifySubscribers();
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
