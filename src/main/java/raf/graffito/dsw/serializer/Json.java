package raf.graffito.dsw.serializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.prototype.ImageItem;

import java.io.File;

public class Json {

    private final ObjectMapper mapper;

    public Json() {
        mapper = new ObjectMapper();

        SimpleModule module = new SimpleModule();

        module.addSerializer(Project.class, new ProjectSerializer());
        module.addSerializer(Presentation.class, new PresentationSerializer());
        module.addSerializer(Slide.class, new SlideSerializer());
        module.addSerializer(ElementItem.class, new ElementItemSerializer());
        module.addDeserializer(Project.class, new ProjectDeserializer());
        module.addDeserializer(Presentation.class, new PresentationDeserializer());
        module.addDeserializer(Slide.class, new SlideDeserializer());
        module.addDeserializer(ElementItem.class, new ElementItemDeserializer());
        mapper.registerModule(module);
    }

    public void saveProject(File file, Project project) throws Exception {
        mapper.writeValue(file, project);
    }

    public Project loadProject(File file) throws Exception {
        try {
            Project project = mapper.readValue(file, Project.class);

            // 🔥 OVO DODAŠ
            reloadImagesForProject(project);

            setupParentReferences(project);

            return project;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    private void reloadImagesForProject(Project project) {
        if (project == null || project.getChildren() == null) return;

        for (GraffNode child : project.getChildren()) {
            if (child instanceof Presentation pres) {
                reloadImagesForPresentation(pres);
            } else if (child instanceof Slide slide) {
                reloadImagesForSlide(slide);
            }
        }
    }

    private void reloadImagesForPresentation(Presentation pres) {
        if (pres.getChildren() == null) return;

        for (GraffNode slideNode : pres.getChildren()) {
            if (slideNode instanceof Slide slide) {
                reloadImagesForSlide(slide);
            }
        }
    }

    private void reloadImagesForSlide(Slide slide) {
        if (slide.getElements() == null) return;

        for (ElementItem el : slide.getElements()) {
            if (el instanceof ImageItem img) {
                // 🔥 BITNO: Učitaj sliku ponovo iz putanje
                if (img.getImagePath() != null && !img.getImagePath().isEmpty()) {
                    try {
                        img.loadImage(); // Ova metoda treba da postoji u ImageItem
                    } catch (Exception e) {
                        System.err.println("Greška pri učitavanju slike: " + img.getImagePath());
                        e.printStackTrace();
                    }
                }
            }
        }
    }
    private void setupParentReferences(Project project) {
        if (project == null || project.getChildren() == null) return;

        for (GraffNode child : project.getChildren()) {
            if (child instanceof Presentation pres) {
                pres.setParent(project);
                setupPresentationReferences(pres);
            } else if (child instanceof Slide slide) {
                slide.setParent(project);
                setupSlideReferences(slide);
            }
        }
    }

    private void setupPresentationReferences(Presentation pres) {
        if (pres.getChildren() == null) return;

        for (GraffNode slideNode : pres.getChildren()) {
            if (slideNode instanceof Slide slide) {
                slide.setParent(pres);
                setupSlideReferences(slide);
            }
        }
    }

    private void setupSlideReferences(Slide slide) {
        if (slide.getElements() == null) return;

        for (ElementItem el : slide.getElements()) {
            el.setSlide(slide); // BITNO: Postavi referencu na slide
            el.setParent(slide); // Postavi parent (GraffNode)
        }
    }
}