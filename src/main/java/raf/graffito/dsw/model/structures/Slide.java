package raf.graffito.dsw.model.structures;

import lombok.Getter;
import raf.graffito.dsw.model.composite.GraffLeaf;
import raf.graffito.dsw.model.composite.GraffNode;

import java.io.Serializable;

@Getter
public class Slide extends GraffLeaf implements Serializable {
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
}
