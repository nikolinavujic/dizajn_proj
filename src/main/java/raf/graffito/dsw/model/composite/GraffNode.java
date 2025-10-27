package raf.graffito.dsw.model.composite;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public abstract class GraffNode {
    private GraffNode parent;

    public GraffNode(GraffNode parent) {
        this.parent = parent;
    }

    public GraffNode findByName(String name) {
        if(this.toString().equals(name))
            return this;
        return null;
    }
}
