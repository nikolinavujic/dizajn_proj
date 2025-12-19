package raf.graffito.dsw.serializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;

import java.io.IOException;

public class SlideDeserializer extends StdDeserializer<Slide> {

    public SlideDeserializer() {
        super(Slide.class);
    }

    @Override
    public Slide deserialize(JsonParser p,
                             DeserializationContext ctxt)
            throws IOException {

        JsonNode node = p.getCodec().readTree(p);

        Object parentObj = ctxt.getAttribute("parent");
        Slide slide;

        if (parentObj instanceof Presentation pres) {
            slide = new Slide(pres, node.get("title").asText());
        } else if (parentObj instanceof Project proj) {
            slide = new Slide(proj, node.get("title").asText());
        } else {
            throw new IOException("Nevalidan parent za Slide");
        }

        // ELEMENTI
        if (node.has("elements")) {
            for (JsonNode elNode : node.get("elements")) {

                // ⬇⬇⬇ OVO JE KLJUČ
                ctxt.setAttribute("parent", slide);

                ElementItem el = ctxt.readValue(
                        elNode.traverse(p.getCodec()),
                        ElementItem.class
                );

                slide.addElement(el);
            }
        }


        return slide;
    }
}
