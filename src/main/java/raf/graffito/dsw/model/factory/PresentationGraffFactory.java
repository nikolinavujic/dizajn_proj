package raf.graffito.dsw.model.factory;

import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;

public class PresentationGraffFactory extends GraffNodeFactory {

    @Override
    public GraffNode createNode(GraffNode parent) {
        if (parent instanceof Project pr) {
            return new Presentation(pr, null);
        }
        return null;
    }
}
