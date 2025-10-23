package raf.graffito.dsw.model;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;

@Getter
@Setter

public class Presentation extends GraffNodeComposite{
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
