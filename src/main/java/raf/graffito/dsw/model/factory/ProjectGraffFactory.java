package raf.graffito.dsw.model.factory;

import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Workspace;

public class ProjectGraffFactory extends GraffNodeFactory {

    @Override
    public GraffNode createNode(GraffNode parent) {
        if (parent instanceof Workspace ws) {
            return new Project(ws, null, "");
        }
        return null;
    }
}
