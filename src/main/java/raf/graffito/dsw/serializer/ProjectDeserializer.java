package raf.graffito.dsw.serializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import raf.graffito.dsw.core.ApplicationFramework;
import raf.graffito.dsw.model.decorator.SimpleColor;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.model.structures.Workspace;

import java.io.IOException;

public class ProjectDeserializer extends StdDeserializer<Project> {

    public ProjectDeserializer() {
        super(Project.class);
    }

    @Override
    public Project deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {

        JsonNode node = p.getCodec().readTree(p);

        Workspace workspace = ApplicationFramework.getInstance()
                .getGraffRepository()
                .getWorkspace();

        if (node.get("title") == null || node.get("author") == null) {
            throw new IOException("Neispravan JSON fajl");
        }
        Project project = new Project(
                workspace,
                node.get("title").asText(),
                node.get("author").asText()
        );

        if (node.has("graffColor")) {
            JsonNode colorNode = node.get("graffColor");
            int r = colorNode.has("r") ? colorNode.get("r").asInt() : 0;
            int g = colorNode.has("g") ? colorNode.get("g").asInt() : 0;
            int b = colorNode.has("b") ? colorNode.get("b").asInt() : 0;

            // Napravi novi SimpleColor i setuj ga
            SimpleColor base = new raf.graffito.dsw.model.decorator.SimpleColor(r, g, b);
            project.setGraffColor(base);
        }

        if (node.has("children")) {
            for (JsonNode childNode : node.get("children")) {
                ctxt.setAttribute("parent", project);

                // 🔥 bitno: proveri type
                String type = childNode.has("type") ? childNode.get("type").asText() : "presentation";

                if (type.equalsIgnoreCase("presentation")) {
                    Presentation pres = ctxt.readValue(
                            childNode.traverse(p.getCodec()),
                            Presentation.class
                    );
                    pres.setParent(project);
                    project.getChildren().add(pres);
                } else if (type.equalsIgnoreCase("slide")) {
                    Slide slide = ctxt.readValue(
                            childNode.traverse(p.getCodec()),
                            Slide.class
                    );
                    slide.setParent(project);
                    project.getChildren().add(slide);
                } else {
                    throw new IOException("Nepoznat child type u projektu: " + type);
                }
            }
        }

        return project;
    }
}
