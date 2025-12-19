package raf.graffito.dsw.json.deserializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import raf.graffito.dsw.core.ApplicationFramework;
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
    public Project deserialize(JsonParser p,
                               DeserializationContext ctxt) throws IOException {

        JsonNode node = p.getCodec().readTree(p);

        // UZMI WORKSPACE
        Workspace workspace = ApplicationFramework.getInstance()
                .getGraffRepository()
                .getWorkspace();

        // NAPRAVI PROJECT KAKO TVOJ MODEL ZAHTEVA
        if (node.get("title") == null || node.get("author") == null) {
            throw new IOException("Neispravan JSON fajl");
        }
        Project project = new Project(
                workspace,
                node.get("title").asText(),
                node.get("author").asText()
        );

        // CHILDREN = PRESENTATIONS
        for (JsonNode presNode : node.get("children")) {
            ctxt.setAttribute("parent", project);

            Presentation pres = ctxt.readValue(
                    presNode.traverse(p.getCodec()),
                    Presentation.class
            );
            project.addChild(pres);
        }

        return project;
    }

}
