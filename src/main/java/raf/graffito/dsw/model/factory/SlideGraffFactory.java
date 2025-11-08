package raf.graffito.dsw.model.factory;

import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Slide;

public class SlideGraffFactory extends GraffNodeFactory {

    @Override
    public GraffNode createNode(GraffNode parent) {
        if (parent instanceof Project pr) {
            return new Slide(pr, null);
        } else if (parent instanceof Presentation pres) {
            return new Slide(pres, null);
        }
        return null;
    }
}
