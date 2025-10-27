package raf.graffito.dsw.observer;

import raf.graffito.dsw.model.message.Poruka;

//genericki interfejs - <T>
public interface ISubscriber<T> {

    void update(T poruka);
}
