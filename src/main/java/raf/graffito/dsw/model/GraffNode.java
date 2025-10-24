package raf.graffito.dsw.model;

public abstract class GraffNode {
    private GraffNode parent;

    public GraffNode(GraffNode parent) {
        this.parent = parent;
    }

    public GraffNode getParent() {
        return parent;
    }

    public void setParent(GraffNode parent) {
        this.parent = parent;
    }

    public GraffNode findByName(String name) {
        if(this.toString().equals(name))
            return this;
        return null;
    }
}
