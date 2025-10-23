package raf.graffito.dsw.model;

public class Slide extends GraffLeaf{
    //Slajd ne može sadržati druge slajdove
    public Slide(GraffNode parent) {
        super(parent);
    }
}
