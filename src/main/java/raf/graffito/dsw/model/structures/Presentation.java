package raf.graffito.dsw.model.structures;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;
import raf.graffito.dsw.observer.IPublisher;
import raf.graffito.dsw.observer.ISubscriber;

import javax.swing.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Presentation extends GraffNodeComposite implements Serializable, IPublisher {
    private String naziv;
    private int nextSlideNum = 1;

    private final List<ISubscriber> subscribers = new ArrayList<>();

    public Presentation(GraffNode parent, String naziv) {
        super(parent, naziv);
        this.naziv = naziv;

        if (parent instanceof Project proj) {
            MainFrame frame = MainFrame.getInstance();
            if (frame.getCurrProject() == proj) {
                SwingUtilities.invokeLater(() -> {
                    frame.updateDpPanel(this);
                });
            }
        }
    }

    @Override
    public void addChild(GraffNode child) {
        if (!(child instanceof Slide slide)) return;
        String base = "Slide ";
        String newName = base + nextSlideNum;
        while (findByName(newName) != null) {
            nextSlideNum++;
            newName = base + nextSlideNum;
        }
        slide.setNaziv(newName);
        slide.setParent(this);
        super.addChild(slide);
        nextSlideNum++;
        notifySubscribers();
    }

    @Override
    public void removeChild(GraffNode child) {
        super.removeChild(child);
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
}
