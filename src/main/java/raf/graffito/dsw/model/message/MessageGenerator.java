package raf.graffito.dsw.model.message;
import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.observer.IPublisher;
import raf.graffito.dsw.observer.ISubscriber;
import raf.graffito.dsw.model.logger.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

@Getter
@Setter

public class MessageGenerator implements IPublisher{
    private String content;
    private TipPoruke type;
    private String timestamp;
    private ArrayList<ISubscriber> subscribers = new ArrayList<>();

    @Override
    public void addSubscriber(ISubscriber sub) {
        if(sub != null && !subscribers.contains(sub)){
            subscribers.add(sub);
        }
    }

    @Override
    public void removeSubscriber(ISubscriber sub) {
        if(sub != null && subscribers.contains(sub)){
            subscribers.remove(sub);
        }
    }

    @Override
    public void notifySubscribers() {
        for(ISubscriber subscriber : subscribers){
            subscriber.updateState();
        }
    }

    public void generisiPoruku(String content, TipPoruke type){
        this.content = content;
        this.type = type;
        LocalDateTime datumVreme = LocalDateTime.now();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");
        this.timestamp = datumVreme.format(format);
        notifySubscribers();
    }
}
