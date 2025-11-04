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
    private int nextSlideNum = 1;

    public Presentation(GraffNode parent, String naziv) {
        super(parent, naziv);
        this.naziv = naziv;
    }

    public void addSlide(Slide slide){
        if(slide != null && !slajdoviPrez.contains(slide)) {
            while(true){
                String newName = "Slide " + nextSlideNum;
                if(!existsSlideByName(newName)){
                    slide.setNaziv(newName);
                    slide.setName(newName);
                    slide.setParent(this);
                    slajdoviPrez.add(slide);
                    addChild(slide);
                    nextSlideNum++;
                    break;
                }
                nextSlideNum++;
            }
        }
    }

    public void removeSlide(Slide slide){
        if(slide != null){
            slajdoviPrez.remove(slide);
            removeChild(slide);
        }
    }

    private boolean existsSlideByName(String naziv){
        for(Slide s : slajdoviPrez){
            if(s.getName().equalsIgnoreCase(naziv)){
                return true;
            }
        }
        return false;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
        super.setName(naziv);
    }
}
