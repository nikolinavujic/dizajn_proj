package raf.graffito.dsw.model.structures;
import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;

import java.util.ArrayList;

@Getter
@Setter

public class Project extends GraffNodeComposite {
    private String title;
    private String author;
    private final ArrayList<Presentation> prezentacijeProj = new ArrayList<>();
    private final ArrayList<Slide> slajdoviProj = new ArrayList<>();
    private int number = 0;

    private int nextPresentationNum = 1;
    private int nextSlideNum = 1;

    public Project(GraffNode parent, String title, String author) {
        super(parent, title);
        this.title = title;
        this.author = author;
    }

    public void addPresentation(Presentation presentation){
        if(presentation != null && !prezentacijeProj.contains(presentation)){
            if(presentation.getNaziv() == null || presentation.getNaziv().isBlank()){
                presentation.setNaziv("Presentation " + nextPresentationNum++);
            }
            presentation.setParent(this);
            prezentacijeProj.add(presentation);
            addChild(presentation);
            number += presentation.getSlajdoviPrez().size(); //?
        }
    }

    public void addSlide(Slide slide){
        if(slide != null && !slajdoviProj.contains(slide)) {
            if(slide.getNaziv() == null || slide.getNaziv().isBlank()){
                slide.setNaziv("Slide " + nextSlideNum++);
            }
            slide.setParent(this);
            slajdoviProj.add(slide);
            addChild(slide);
        }
    }

    public void removeSlide(Slide slide){
        if(slide != null){
            slajdoviProj.remove(slide);
            removeChild(slide);
            number--;
            if(slajdoviProj.isEmpty()) nextSlideNum = 1;
        }
    }

    public void setTitle(String title) {
        this.title = title;
        super.setName(title);
    }
}
