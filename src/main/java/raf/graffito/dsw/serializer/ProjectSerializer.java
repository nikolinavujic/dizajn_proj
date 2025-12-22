package raf.graffito.dsw.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.composite.GraffNode;

import java.io.IOException;

public class ProjectSerializer extends StdSerializer<Project> {

    public ProjectSerializer() {
        super(Project.class);
    }

    @Override
    public void serialize(Project project, JsonGenerator gen, SerializerProvider provider) throws IOException {

        gen.writeStartObject();

        gen.writeStringField("type", "project");
        gen.writeStringField("title", project.getTitle());
        gen.writeStringField("author", project.getAuthor());

        if (project.getGraffColor() != null) {
            gen.writeObjectFieldStart("graffColor");
            gen.writeNumberField("r", project.getR());
            gen.writeNumberField("g", project.getG());
            gen.writeNumberField("b", project.getB());
            gen.writeEndObject();
        }

        gen.writeArrayFieldStart("children");
        for (GraffNode child : project.getChildren()) {
            gen.writeObject(child);   // Presentation / Slide
        }
        gen.writeEndArray();

        gen.writeEndObject();
    }
}
