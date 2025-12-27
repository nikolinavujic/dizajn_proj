package raf.graffito.dsw.model.structures;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.gui.swing.tree.GraffTreeImpl;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;
import raf.graffito.dsw.model.space.AreaSumSpaceCheckStrategy;
import raf.graffito.dsw.model.space.SlideSpaceContext;
import raf.graffito.dsw.observer.IPublisher;
import raf.graffito.dsw.observer.ISubscriber;
import raf.graffito.dsw.prototype.ElementItem;

import java.awt.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Slide extends GraffNodeComposite implements Serializable, IPublisher {

    private String naziv;
    private int width = 800;
    private int height = 600;
    private final List<ISubscriber> subscribers = new ArrayList<>();
    private final List<ElementItem> elements = new ArrayList<>();
    private final List<ElementItem> selectedElements = new ArrayList<>();
    private SlideSpaceContext spaceContext = new SlideSpaceContext();

    public Slide(GraffNode parent, String naziv) {
        super(parent, naziv);
        this.naziv = naziv;

        spaceContext.setStrategy(new AreaSumSpaceCheckStrategy());
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
        super.setName(naziv);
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

    public void addElement(ElementItem e) {
        elements.add(e);
        notifySubscribers();
    }

    public void removeElement(ElementItem e) {
        elements.remove(e);
        selectedElements.remove(e);
        e.setSelected(false);
        notifySubscribers();
    }

    public void clearSelection() {
        for (ElementItem el : selectedElements)
            el.setSelected(false);
        selectedElements.clear();
    }

    public void addToSelection(ElementItem el) {
        if (!selectedElements.contains(el)) {
            selectedElements.add(el);
            el.setSelected(true);
        }
    }

    public void selectAt(int x, int y) {
        clearSelection();
        for (int i = elements.size() - 1; i >= 0; i--) {
            ElementItem el = elements.get(i);
            if (el.containsPoint(x, y, 1.0)) {
                addToSelection(el);
                break;
            }
        }
    }

    public ElementItem getSingleSelected() {
        if (selectedElements.isEmpty()) return null;
        return selectedElements.get(0);
    }

}
