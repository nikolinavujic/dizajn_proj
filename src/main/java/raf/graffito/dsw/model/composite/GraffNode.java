package raf.graffito.dsw.model.composite;

import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter

public abstract class GraffNode {
    private GraffNode parent;
    private String name;

    public GraffNode(GraffNode parent, String name) {
        this.parent = parent;
        this.name = name;
    }

    public abstract GraffNode findByName(String name);
}
