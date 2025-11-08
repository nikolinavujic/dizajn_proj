package raf.graffito.dsw.model.repository;

import raf.graffito.dsw.model.factory.GraffNodeFactory;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Workspace;

public interface GraffRepository {
    Workspace getWorkspace();

    GraffNodeFactory getNodeFactory();
}
