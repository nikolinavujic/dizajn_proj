package raf.graffito.dsw.model.structures;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter

public class Workspace extends GraffNodeComposite implements Serializable {

    private int nextProjectNum = 1;

    public Workspace(String name) {
        super(null, name);
    }
    @Override
    public void addChild(GraffNode child) {
        if (!(child instanceof Project project)) return;
        String base = "Project ";
        String newName = base + nextProjectNum;
        while (findByName(newName) != null) {
            nextProjectNum++;
            newName = base + nextProjectNum;
        }
        project.setTitle(newName);
        project.setParent(this);
        super.addChild(project);
        nextProjectNum++;
    }

    @Override
    public void removeChild(GraffNode child) {
        super.removeChild(child);
        if (getChildren().isEmpty()) nextProjectNum = 1;
    }
}
