package raf.graffito.dsw.model.structures;

import raf.graffito.dsw.model.composite.GraffLeaf;
import raf.graffito.dsw.model.composite.GraffNode;

public class Slide extends GraffLeaf {
    //Slajd ne može sadržati druge slajdove
    public Slide(GraffNode parent) {
        super(parent);
    }
}
