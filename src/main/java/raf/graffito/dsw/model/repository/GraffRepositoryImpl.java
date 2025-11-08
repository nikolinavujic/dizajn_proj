package raf.graffito.dsw.model.repository;

import lombok.Getter;
import raf.graffito.dsw.model.factory.ConcreteGraffNodeFactory;
import raf.graffito.dsw.model.factory.GraffNodeFactory;
import raf.graffito.dsw.model.structures.Workspace;

@Getter
public class GraffRepositoryImpl implements GraffRepository {
    private final Workspace workspace;
    private final GraffNodeFactory nodeFactory;

    public GraffRepositoryImpl() {
        workspace = new Workspace("Workspace");
        nodeFactory = new ConcreteGraffNodeFactory();
    }
}
