package raf.graffito.dsw.model.factory;

import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.model.structures.Workspace;

public class ConcreteGraffNodeFactory extends GraffNodeFactory {

    @Override
    public GraffNode createNode(GraffNode parent, String type) {
        if (parent instanceof Workspace ws && type.equalsIgnoreCase("Project")) {
            return new Project(ws, null, "");
        }

        if (parent instanceof Project pr) {
            if (type.equalsIgnoreCase("Presentation")) {
                return new Presentation(pr, null);
            }
            if (type.equalsIgnoreCase("Slide")) {
                return new Slide(pr, null);
            }
        }

        if (parent instanceof Presentation pres) {
            return new Slide(pres, null);
        }
        return null;
    }
}
