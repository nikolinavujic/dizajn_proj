package raf.graffito.dsw.serializer;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import raf.graffito.dsw.model.structures.Presentation;
import raf.graffito.dsw.model.structures.Project;
import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;
import raf.graffito.dsw.prototype.ImageItem;

import java.io.IOException;

public class SlideDeserializer extends StdDeserializer<Slide> {

    public SlideDeserializer() {
        super(Slide.class);
    }

    @Override
    public Slide deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);

        String naziv = node.get("naziv").asText(); // naziv pre nego što kreiraš slide

        Object parentObj = ctxt.getAttribute("parent");
        if (parentObj == null)
            throw new IOException("Parent za slide nije postavljen");

        Slide slide;
        if (parentObj instanceof Presentation pres) {
            slide = new Slide(pres, naziv);
        } else if (parentObj instanceof Project proj) {
            slide = new Slide(proj, naziv);
        } else {
            throw new IOException("Nevalidan parent za Slide");
        }

        // deserializacija elemenata
        if (node.has("elements")) {
            for (JsonNode elNode : node.get("elements")) {
                ctxt.setAttribute("parent", slide); // postavi parent za elemente
                ElementItem el = ctxt.readValue(elNode.traverse(p.getCodec()), ElementItem.class);

                // 🔥 BITNO: Ako je element ImageItem, učitaj sliku odmah
                if (el instanceof ImageItem imgItem) {
                    if (imgItem.getImagePath() != null && !imgItem.getImagePath().isEmpty()) {
                        imgItem.loadImage(); // Učitaj sliku odmah
                    }
                }

                slide.addElement(el);
            }
        }
        return slide;
    }
}
