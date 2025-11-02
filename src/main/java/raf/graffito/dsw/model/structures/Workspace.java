package raf.graffito.dsw.model.structures;

import lombok.Getter;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;

import java.util.ArrayList;

@Getter

public class Workspace extends GraffNodeComposite {
    private final ArrayList<Project> projekti = new ArrayList<>();
    private int nextProjectNum = 1;

    public Workspace(String name) {
        super(null, name);
    }

    public void addProject(Project project){
        if(project != null && !projekti.contains(project)){
            if(project.getTitle() == null || project.getTitle().isBlank()) {
                project.setTitle("Project " + nextProjectNum++);
            }
            project.setParent(this);
            projekti.add(project);
            addChild(project);
        }
    }

    public void removeProject(Project project){
        if(project != null){
            projekti.remove(project);
            removeChild(project);
            if(projekti.isEmpty()) nextProjectNum = 1;
        }
    }
}
