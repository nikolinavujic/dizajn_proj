package raf.graffito.dsw.serializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Slide;

import java.io.IOException;

public class PresentationDeserializer extends StdDeserializer<Presentation> {

    public PresentationDeserializer() {
        super(Presentation.class);
    }

    @Override
    public Presentation deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {

        JsonNode node = p.getCodec().readTree(p);

        Project parent = (Project) ctxt.getAttribute("parent");
        if (parent == null)
            throw new IOException("Parent Project nije postavljen");

        // 🔥 BITNO
        Presentation pres = new Presentation(
                parent,
                node.get("naziv").asText()
        );

        if (node.has("children")) {
            for (JsonNode slideNode : node.get("children")) {
                ctxt.setAttribute("parent", pres);

                Slide slide = ctxt.readValue(
                        slideNode.traverse(p.getCodec()),
                        Slide.class
                );
                slide.setParent(pres);
                pres.getChildren().add(slide);
            }
        }

        return pres;
    }

}
