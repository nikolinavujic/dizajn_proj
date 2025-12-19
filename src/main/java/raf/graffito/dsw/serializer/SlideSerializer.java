package raf.graffito.dsw.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;

import java.io.IOException;

public class SlideSerializer extends StdSerializer<Slide> {

    public SlideSerializer() {
        super(Slide.class);
    }

    @Override
    public void serialize(Slide slide, JsonGenerator gen,
                          SerializerProvider provider) throws IOException {

        gen.writeStartObject();
        gen.writeStringField("type", "slide");
        gen.writeStringField("title", slide.getNaziv());

        gen.writeArrayFieldStart("elements");
        for (ElementItem el : slide.getElements()) {
            gen.writeObject(el);
        }
        gen.writeEndArray();

        gen.writeEndObject();
    }
}
