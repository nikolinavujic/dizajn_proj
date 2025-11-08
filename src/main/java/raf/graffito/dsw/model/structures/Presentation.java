package raf.graffito.dsw.model.structures;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;
import raf.graffito.dsw.observer.IPublisher;
import raf.graffito.dsw.observer.ISubscriber;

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
    }

    @Override
    public void addChild(GraffNode child) {
        if (!(child instanceof Slide slide)) return;
        while (true) {
            String newName = "Slide " + nextSlideNum;
            if (!existsChildByName(newName)) {
                slide.setNaziv(newName);
                slide.setName(newName);
                slide.setParent(this);
                super.addChild(slide);
                nextSlideNum++;
                break;
            }
            nextSlideNum++;
        }
    }

    @Override
    public void removeChild(GraffNode child) {
        super.removeChild(child);
    }

    private boolean existsChildByName(String naziv) {
        return getChildren().stream().anyMatch(c -> c.getName().equalsIgnoreCase(naziv));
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
