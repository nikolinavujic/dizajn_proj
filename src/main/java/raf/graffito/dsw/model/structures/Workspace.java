package raf.graffito.dsw.model.structures;

import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;

import java.io.Serializable;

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
        while (true) {
            String newName = "Project " + nextProjectNum;
            if (!existsChildByName(newName)) {
                project.setTitle(newName);
                project.setName(newName);
                project.setParent(this);
                super.addChild(project);
                nextProjectNum++;
                break;
            }
            nextProjectNum++;
        }
    }

    @Override
    public void removeChild(GraffNode child) {
        super.removeChild(child);
        if (getChildren().isEmpty()) nextProjectNum = 1;
    }

    private boolean existsChildByName(String title) {
        return getChildren().stream().anyMatch(c -> c.getName().equalsIgnoreCase(title));
    }
}
