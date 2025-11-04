package raf.graffito.dsw.model.structures;
import lombok.Getter;
import lombok.Setter;
import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.gui.swing.message.TipPoruke;
import raf.graffito.dsw.gui.swing.tree.model.GraffTreeItem;
import raf.graffito.dsw.gui.swing.tree.view.GraffTreeView;
import raf.graffito.dsw.gui.swing.view.MainFrame;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.composite.GraffNodeComposite;

import javax.swing.*;
import javax.swing.tree.DefaultTreeModel;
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
                while(true){
                    String newName = "Presentation " + nextPresentationNum;
                    if(!existsPresentationByName(newName)){
                        presentation.setNaziv(newName);
                        presentation.setName(newName);
                        presentation.setParent(this);
                        prezentacijeProj.add(presentation);
                        addChild(presentation);
                        nextPresentationNum++;
                        number += presentation.getSlajdoviPrez().size();
                        break;
                    }
                    nextPresentationNum++;
                }
            }
        }
    }

    public void removePresentation(Presentation presentation){
        if(presentation != null){
            prezentacijeProj.remove(presentation);
            removeChild(presentation);
            number -= presentation.getSlajdoviPrez().size();
        }

        if(prezentacijeProj.isEmpty() && slajdoviProj.isEmpty()){
            if(getParent() instanceof Workspace ws){
                ws.removeProject(this);
                SwingUtilities.invokeLater(() -> {
                    GraffTreeView treeView = MainFrame.getInstance().getGraffTree().getGraffTreeView();
                    DefaultTreeModel model = (DefaultTreeModel) treeView.getModel();
                    GraffTreeItem root = (GraffTreeItem) model.getRoot();
                    GraffTreeItem zaBrisanje = findTreeItem(root, this);
                    if(zaBrisanje != null){
                        model.removeNodeFromParent(zaBrisanje);
                        SwingUtilities.updateComponentTreeUI(treeView);
                    }
                });
                ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Projekat je obrisan jer nema vise sadrzaja!", TipPoruke.OBAVESTENJE);
            }
        }
    }

    public void addSlide(Slide slide){
        if(slide != null && !slajdoviProj.contains(slide)) {
            if(slide.getNaziv() == null || slide.getNaziv().isBlank()){
                while(true){
                    String newName = "Slide " + nextSlideNum;
                    if(!existsSlideByName(newName)){
                        slide.setNaziv(newName);
                        slide.setName(newName);
                        slide.setParent(this);
                        slajdoviProj.add(slide);
                        addChild(slide);
                        nextSlideNum++;
                        number++;
                        break;
                    }
                    nextSlideNum++;
                }
            }
        }
    }

    public void removeSlide(Slide slide){
        if(slide != null){
            slajdoviProj.remove(slide);
            removeChild(slide);
            number--;
            if(slajdoviProj.isEmpty()) nextSlideNum = 1;

            if(prezentacijeProj.isEmpty() && slajdoviProj.isEmpty()){
                if(getParent() instanceof Workspace ws){
                    ws.removeProject(this);
                    SwingUtilities.invokeLater(() -> {
                        GraffTreeView treeView = MainFrame.getInstance().getGraffTree().getGraffTreeView();
                        DefaultTreeModel model = (DefaultTreeModel) treeView.getModel();
                        GraffTreeItem root = (GraffTreeItem) model.getRoot();
                        GraffTreeItem zaBrisanje = findTreeItem(root, this);
                        if(zaBrisanje != null){
                            model.removeNodeFromParent(zaBrisanje);
                            SwingUtilities.updateComponentTreeUI(treeView);
                        }
                    });
                    ApplicationFramework.getInstance().getMessageGenerator().generisiPoruku("Projekat je obrisan jer nema vise sadrzaja!", TipPoruke.OBAVESTENJE);
                }
            }
        }
    }

    private boolean existsPresentationByName(String naziv){
        for(Presentation p : prezentacijeProj){
            if(p.getName().equalsIgnoreCase(naziv)){
                return true;
            }
        }
        return false;
    }

    private boolean existsSlideByName(String naziv){
        for(Slide s : slajdoviProj){
            if(s.getName().equalsIgnoreCase(naziv)){
                return true;
            }
        }
        return false;
    }

    private GraffTreeItem findTreeItem(GraffTreeItem root, Project project) {
        if(root.getGraffNode().equals(project)) return root;
        for(int i = 0; i < root.getChildCount(); i++){
            GraffTreeItem pronadjen = findTreeItem((GraffTreeItem) root.getChildAt(i), project);
            if(pronadjen != null) return pronadjen;
        }
        return null;
    }


    public void setTitle(String title) {
        this.title = title;
        super.setName(title);
    }
}
