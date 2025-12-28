package raf.graffito.dsw.model.space;

import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;

public class AreaSumSpaceCheckStrategy implements SpaceCheckStrategy {

    @Override
    public boolean hasEnoughSpace(Slide slide, ElementItem newElement) {
        int slideArea = slide.getWidth() * slide.getHeight();

        int newElementArea = newElement.getWidth() * newElement.getHeight();

        int existingArea = 0;
        for (ElementItem el : slide.getElements()) {
            existingArea += el.getWidth() * el.getHeight();
        }

        int totalOccupiedArea = existingArea + newElementArea;

        double occupiedRatio = (double) totalOccupiedArea / slideArea;
        return occupiedRatio <= 0.80;
    }
}
