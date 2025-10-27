package raf.graffito.dsw.model.message;
import raf.graffito.dsw.observer.IPublisher;
import raf.graffito.dsw.observer.ISubscriber;
import raf.graffito.dsw.model.logger.Logger;

import java.util.ArrayList;

public class MessageGenerator implements IPublisher<Poruka> {
    private Poruka poruka;

    private ArrayList<ISubscriber<Poruka>> subscribers = new ArrayList<>();

    @Override
    public void addSubscriber(ISubscriber sub) {
        if(sub != null && !subscribers.contains(sub)){
            subscribers.add((Logger) sub);
        }
    }

    @Override
    public void removeSubscriber(ISubscriber sub) {
        if(sub != null && subscribers.contains(sub)){
            subscribers.remove(sub);
        }
    }

    @Override
    public void notifySubscribers(Poruka poruka) {
        for(ISubscriber subscriber : subscribers){
            subscriber.update(poruka);
        }
    }

    public void generisiPoruku(String content, TipPoruke type){
        Poruka poruka = new Poruka(content, type);
        notifySubscribers(poruka);
    }
}
