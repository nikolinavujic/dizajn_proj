package raf.graffito.dsw.observer;

//genericki interfejs - <T>
public interface IPublisher<T> {

    void addSubscriber(ISubscriber<T> var1);

    void removeSubscriber(ISubscriber<T> var2);

    void notifySubscribers(T poruka);
}
