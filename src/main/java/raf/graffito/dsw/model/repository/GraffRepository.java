package raf.graffito.dsw.model.repository;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.model.factory.PresentationGraffFactory;
import raf.graffito.dsw.model.factory.ProjectGraffFactory;
import raf.graffito.dsw.model.factory.SlideGraffFactory;
import raf.graffito.dsw.model.structures.Workspace;

@Setter
@Getter

public class GraffRepository {
    private Workspace workspace;
    private final ProjectGraffFactory projectGraffFactory;
    private final PresentationGraffFactory presentationGraffFactory;
    private final SlideGraffFactory slideGraffFactory;

    public GraffRepository() {
        workspace = new Workspace("Workspace");
        projectGraffFactory = new ProjectGraffFactory();
        presentationGraffFactory = new PresentationGraffFactory();
        slideGraffFactory = new SlideGraffFactory();
    }
}
