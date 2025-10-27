package raf.graffito.dsw.model.structures;
import lombok.Getter;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;

import java.util.ArrayList;

@Getter

public class Workspace extends GraffNodeComposite {
    private ArrayList<Presentation> prezentacije = new ArrayList<>();
    private String naziv;

    public Workspace(GraffNode parent, String naziv) {
        super(parent);
        this.naziv = naziv;
    }

    @Override
    public String dajNaziv() {
        return naziv;
    }

    @Override
    public GraffNode findByName(String name) {
        return super.findByName(name);
    }
}
