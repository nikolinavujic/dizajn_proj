package raf.graffito.dsw.observer;

//genericki interfejs - <T>
public interface IPublisher<T> {

    void addSubscriber(ISubscriber<T> sub1);

    void removeSubscriber(ISubscriber<T> sub2);

    void notifySubscribers(T poruka);
}
