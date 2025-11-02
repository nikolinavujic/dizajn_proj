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

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof GraffNode node)) return false;
        return Objects.equals(name, node.name);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }
}
