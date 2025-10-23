package raf.graffito.dsw.model;
import java.util.ArrayList;

public abstract class GraffNodeComposite extends GraffNode {
    private ArrayList<GraffNode> children = new ArrayList<>();

    public abstract String dajNaziv();

    public GraffNodeComposite(GraffNode parent) {
        super(parent);
    }

    public ArrayList<GraffNode> getChildren() {
        return children;
    }

    public void addChild(GraffNode child) {
        child.setParent(this);
        children.add(child);
    }

    public void removeChild(GraffNode child) {
        children.remove(child);
        child.setParent(null);
    }

    @Override
    public GraffNode findByName(String name) {
        if(dajNaziv().equals(name)){
            return this;
        }
        for(GraffNode dete : children){
            GraffNode pronadjen = (GraffNodeComposite)dete;
            pronadjen = dete.findByName(name);
            if(pronadjen != null){
                return pronadjen;
            }
        }
        return null;
    }
}
