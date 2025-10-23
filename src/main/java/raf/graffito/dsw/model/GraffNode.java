package raf.graffito.dsw.model;

public abstract class GraffNode {
    private GraffNode parent;

    public GraffNode(GraffNode parent) {
        this.parent = parent;
    }

    public void setParent(GraffNode parent) {
        this.parent = parent;
    }

    public GraffNode findByName(String name) {
        return null;
    }
}
