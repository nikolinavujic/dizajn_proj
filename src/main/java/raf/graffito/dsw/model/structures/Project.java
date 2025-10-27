package raf.graffito.dsw.model.structures;
import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;

import java.util.ArrayList;

@Getter
@Setter

public class Project extends GraffNodeComposite {
    private String naslov;
    private String autor;
    private int brSlajdova;

    private ArrayList<Presentation> prezentacijeProj = new ArrayList<>();
    private ArrayList<Slide> slajdoviProj = new ArrayList<>();

    public Project(GraffNode parent, String naslov, String autor, int brSlajdova) {
        super(parent);
        this.naslov = naslov;
        this.autor = autor;
        this.brSlajdova = brSlajdova;
    }

    @Override
    public String dajNaziv() {
        return naslov;
    }
    public boolean jeValidan(){
        if(!prezentacijeProj.isEmpty() || !slajdoviProj.isEmpty())
            return true;
        else return false;
    }
}
