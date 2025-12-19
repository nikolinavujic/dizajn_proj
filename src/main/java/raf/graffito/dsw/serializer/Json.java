package raf.graffito.dsw.serializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.json.deserializer.ProjectDeserializer;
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
            reloadImages(project);

            return project;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    private void reloadImages(Project project) {

        for (GraffNode pChild : project.getChildren()) {

            if (pChild instanceof Presentation pres) {
                for (GraffNode sChild : pres.getChildren()) {
                    if (sChild instanceof Slide slide) {
                        reloadSlideImages(slide);
                    }
                }
            }

            else if (pChild instanceof Slide slide) {
                reloadSlideImages(slide);
            }
        }
    }

    private void reloadSlideImages(Slide slide) {
        if (slide.getElements() == null) return;

        for (ElementItem el : slide.getElements()) {
            if (el instanceof ImageItem img) {
                img.loadImage();
            }
        }
    }
}