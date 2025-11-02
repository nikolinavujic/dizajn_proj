package raf.graffito.dsw.model.structures;

import raf.graffito.dsw.model.composite.GraffLeaf;
import raf.graffito.dsw.model.composite.GraffNode;

public class Slide extends GraffLeaf {
    private String naziv;

    //Slajd ne može sadržati druge slajdove
    public Slide(GraffNode parent, String naziv) {
        super(parent, naziv);
        this.naziv = naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
        super.setName(naziv);
    }

    public String getNaziv() {
        return naziv;
    }
}
