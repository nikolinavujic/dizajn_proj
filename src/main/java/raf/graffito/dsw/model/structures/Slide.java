package raf.graffito.dsw.model.structures;

import lombok.Getter;
import raf.graffito.dsw.model.composite.GraffLeaf;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.observer.IPublisher;
import raf.graffito.dsw.observer.ISubscriber;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Slide extends GraffNode implements Serializable, IPublisher {
    private String naziv;
    private final List<ISubscriber> subscribers = new ArrayList<>();

    public Slide(GraffNode parent, String naziv) {
        super(parent, naziv);
        this.naziv = naziv;
    }

    @Override
    public GraffNode findByName(String name) {
        return null;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
        super.setName(naziv);
    }

    public void addChild(GraffNode child) {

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
