package raf.graffito.dsw.model.space;

import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;

public class AreaSumSpaceCheckStrategy implements SpaceCheckStrategy {

    @Override
    public boolean hasEnoughSpace(Slide slide, ElementItem newElement) {
        int slideArea = slide.getWidth() * slide.getHeight();

        // 1. Površina novog elementa
        int newElementArea = newElement.getWidth() * newElement.getHeight();

        // 2. Saberi površine svih postojećih elemenata
        int existingArea = 0;
        for (ElementItem el : slide.getElements()) {
            existingArea += el.getWidth() * el.getHeight();
        }

        // 3. Ukupna "zauzeta" površina (BEZ OBZIRA NA PREKLAPANJE!)
        int totalOccupiedArea = existingArea + newElementArea;

        // 4. Provera da li je zauzeto više od 80%
        double occupiedRatio = (double) totalOccupiedArea / slideArea;
        return occupiedRatio <= 0.80;  // Dozvoljeno je do 80% zauzeto
    }
}