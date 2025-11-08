package raf.graffito.dsw.model.composite;

import lombok.Getter;

import java.util.ArrayList;

@Getter
public abstract class GraffNodeComposite extends GraffNode {
    private final ArrayList<GraffNode> children = new ArrayList<>();

    public GraffNodeComposite(GraffNode parent, String name) {
        super(parent, name);
    }

    public void addChild(GraffNode child) {
        if (child != null && !children.contains(child)) {
            child.setParent(this);
            children.add(child);
        }
    }

    public void removeChild(GraffNode child) {
        if (child != null) {
            children.remove(child);
            child.setParent(null);
        }
    }


    @Override
    public GraffNode findByName(String name) {
        if (name != null && getName().equals(name)) {
            return this;
        }
        for (GraffNode dete : children) {
            GraffNode pronadjen = dete.findByName(name);
            if (pronadjen != null) return pronadjen;
        }
        return null;
    }
}
