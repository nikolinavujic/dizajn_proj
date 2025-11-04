package raf.graffito.dsw.model.repository;

import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Workspace;

public interface GraffRepository {
    Workspace getWorkspace();
    public void createProject(Project project);
    public void createPresentation(Project project, Presentation presentation);
}
