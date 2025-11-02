package raf.graffito.dsw.observer;

//genericki interfejs - <T>
public interface IPublisher {

    void addSubscriber(ISubscriber sub1);

    void removeSubscriber(ISubscriber sub2);

    void notifySubscribers();
}
