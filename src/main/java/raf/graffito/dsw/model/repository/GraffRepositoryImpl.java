package raf.graffito.dsw.model.repository;

import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Workspace;

public class GraffRepositoryImpl implements GraffRepository{
    private final Workspace workspace;

    public GraffRepositoryImpl() {
        workspace = new Workspace( "Workspace");
    }

    @Override
    public Workspace getWorkspace() {
        return workspace;
    }

    @Override
    public void createProject(Project child) {
        workspace.addProject(child);
    }

    @Override
    public void createPresentation(Project project, Presentation presentation) {
        if(project != null && presentation != null){
            project.addPresentation(presentation);
        }
    }
}
