package raf.graffito.dsw.model.structures;
import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;

import java.util.ArrayList;

@Getter
@Setter

public class Presentation extends GraffNodeComposite {
    private String naziv;
    private ArrayList<Slide> slajdoviPrez = new ArrayList<>();

    public Presentation(GraffNode parent, String naziv) {
        super(parent);
        this.naziv = naziv;
    }

    @Override
    public String dajNaziv() {
        return naziv;
    }
}
