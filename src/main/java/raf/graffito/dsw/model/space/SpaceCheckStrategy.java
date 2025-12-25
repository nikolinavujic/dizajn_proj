package raf.graffito.dsw.model.space;

import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;

public interface SpaceCheckStrategy {
    boolean hasEnoughSpace(Slide slide, ElementItem newElement);
}
