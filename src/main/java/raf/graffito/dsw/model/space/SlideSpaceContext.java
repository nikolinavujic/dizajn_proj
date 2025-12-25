package raf.graffito.dsw.model.space;

import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;

public class SlideSpaceContext {

    private SpaceCheckStrategy strategy;

    public void setStrategy(SpaceCheckStrategy strategy) {
        this.strategy = strategy;
    }

    public boolean checkSpace(Slide slide, ElementItem element) {
        if (strategy == null) return true;
        return strategy.hasEnoughSpace(slide, element);
    }
}
