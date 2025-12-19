package raf.graffito.dsw.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import raf.graffito.dsw.model.composite.GraffNode;
import raf.graffito.dsw.model.structures.Presentation;

import java.io.IOException;

public class PresentationSerializer extends StdSerializer<Presentation> {

    public PresentationSerializer() {
        super(Presentation.class);
    }

    @Override
    public void serialize(Presentation pres, JsonGenerator gen,
                          SerializerProvider provider) throws IOException {

        gen.writeStartObject();
        gen.writeStringField("type", "presentation");
        gen.writeStringField("title", pres.getNaziv());

        gen.writeArrayFieldStart("children");
        for (GraffNode slide : pres.getChildren()) {
            gen.writeObject(slide);
        }
        gen.writeEndArray();

        gen.writeEndObject();
    }
}
