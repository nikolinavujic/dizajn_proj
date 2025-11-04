package raf.graffito.dsw;

import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.model.repository.GraffRepository;
import raf.graffito.dsw.model.repository.GraffRepositoryImpl;

public class AppCore {
    public static void main(String[] args) {
        ApplicationFramework appcore = ApplicationFramework.getInstance();
        GraffRepository graffRepository = new GraffRepositoryImpl();
        appcore.initialize(graffRepository);
    }
}